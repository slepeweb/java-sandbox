package com.slepeweb.cms.control;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.StandardPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.slepeweb.cms.bean.AccessRule;
import com.slepeweb.cms.bean.QandAList;
import com.slepeweb.cms.bean.RestResponse;
import com.slepeweb.cms.bean.Site;
import com.slepeweb.cms.bean.User;
import com.slepeweb.cms.bean.json.Site4Json;
import com.slepeweb.cms.bean.json.User4Json;
import com.slepeweb.cms.constant.FieldName;
import com.slepeweb.cms.service.AccessService;
import com.slepeweb.cms.service.QandAService;
import com.slepeweb.cms.service.SiteService;
import com.slepeweb.cms.service.UserService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/admin")
public class AdminController extends BaseController {
	
	@SuppressWarnings("unused")
	private static Logger LOG = Logger.getLogger(AdminController.class);
	
	@Autowired private UserService userService;
	@Autowired private SiteService siteService;
	@Autowired private QandAService qandAService;
	@Autowired private AccessService accessService;
	
	@RequestMapping(value="/$", method=RequestMethod.GET)
	public String globalAdmin(HttpServletRequest req) {		
		User loggedInUser = getUser(req);
		
		if (loggedInUser == null || ! loggedInUser.isGlobalAdmin()) {
			return "login";
		}
		
		return "admin";
	}
	
	
	@RequestMapping(value="/$/user/{userId}", method=RequestMethod.GET)
	public String personalAdmin(HttpServletRequest req, @PathVariable Long userId, ModelMap model) {
		model.addAttribute("_user", this.userService.get(userId));
		return "userAdmin";
	}
	
	@RequestMapping(value="/sites", method=RequestMethod.GET, produces="application/json")
	@ResponseBody
	public RestResponse allSites(HttpServletRequest req) throws Exception { 
		
		List<Site4Json> sites = new ArrayList<Site4Json>();
		
		for (Site s : this.siteService.getAllSites()) {
			sites.add(new Site4Json(s));
		}
		
		return new RestResponse().setData(sites);
	}

	@RequestMapping(value="/user/form", method=RequestMethod.GET, produces="application/json")
	@ResponseBody
	public RestResponse userForm(HttpServletRequest req) throws Exception { 		
		
		// siteId is not required for a non global admin to update his personal details
		String siteIdStr = req.getParameter("siteId");
		if (StringUtils.isBlank(siteIdStr)) {
			siteIdStr = "0";
		}		
		Long siteId = Long.valueOf(siteIdStr);
		
		Long targetUserId = Long.valueOf(req.getParameter("userId"));
		User loggedInUser = getUser(req);

		RestResponse resp = checkUserUpsertCredentials(loggedInUser, targetUserId);
		if (resp.isError()) {
			return resp;
		}
		
		//  This ensures targetUser is not null, and has an id of 0 if new
		User targetUser = getUser(targetUserId);
		
		List<User4Json> allUsers = new ArrayList<User4Json>();		
		for (User u : this.userService.getAll()) {
			allUsers.add(new User4Json(u));
		}
		
		List<String> allRoles4Site = this.userService.getRoles(targetUserId, siteId);
		QandAList qandAs = this.qandAService.getQandAList(targetUser);

		
		return new RestResponse().setData(new Object[] {
				new User4Json(targetUser), 
				allUsers, 
				allRoles4Site,
				qandAs.getList(),
				loggedInUser.isGlobalAdmin()}); 
	}
	
	private RestResponse checkUserUpsertCredentials(User loggedInUser, Long targetUserId) {
		RestResponse resp = new RestResponse();

		if (targetUserId > 0) {
			if (! (loggedInUser.isGlobalAdmin() || loggedInUser.getId().equals(targetUserId))) {
				return resp.setError(true).
						addMessage(String.format("Logged-in user (%s) has no rights to see details for selected user (%d)", 
								loggedInUser.getAlias(), targetUserId));
			}
		}
		else {
			if (! loggedInUser.isGlobalAdmin()) {
				return resp.setError(true).
						addMessage(String.format("Logged-in user (%s) has no rights to add a new user", 
								loggedInUser.getAlias(), targetUserId));
			}
		}

		return resp;
	}
	
	private User getUser(long targetUserId) {
		if (targetUserId > 0) {
			return this.userService.get(targetUserId);
		}
		
		User u = new User();
		u.setCmsService(this.cmsService);
		u.setId(0L);
		return u;
	}
	
	@RequestMapping(value="/user/save", method=RequestMethod.POST, produces="application/json")
	@ResponseBody
	public RestResponse saveUser(HttpServletRequest req) throws Exception {
 		
		Long targetUserId = Long.valueOf(req.getParameter("userId"));
		User loggedInUser = getUser(req);

		RestResponse resp = checkUserUpsertCredentials(loggedInUser, targetUserId);
		if (resp.isError()) {
			return resp;
		}
		
		//  This ensures targetUser is not null, and has an id of 0 if new
		User u = getUser(targetUserId);
		boolean isNew = u.isNew();
				
		// First update names, addresses, etc.
		u.setAlias(req.getParameter(FieldName.ALIAS));
		u.setFirstName(req.getParameter(FieldName.FIRSTNAME));
		u.setLastName(req.getParameter(FieldName.LASTNAME));
		u.setEmail(req.getParameter(FieldName.EMAIL));
		u.setPhone(req.getParameter(FieldName.PHONE));
		
		if (! u.isDefined4Insert()) {
			resp.setError(true).addMessage("User NOT saved - missing data");
			return resp;
		}
		
		// Now update secret Q and A's
		QandAList qal = new QandAList().fillFromRequest(req, 3).trim();
		this.qandAService.update(u, qal);
		
		/*
		 * TODO: Move multiple db ops into a service class, wrapped by a db transacction
		 */
		
		if (isNew) {
			u = this.userService.save(u);
		}
		else {
			this.userService.updateCore(u);
		}
				
		String password = req.getParameter("password");
		if (StringUtils.isNotBlank(password)) {
			StandardPasswordEncoder encoder = new StandardPasswordEncoder();
			u.setPassword(encoder.encode(password));
			this.userService.updatePassword(u);
			resp.addMessage("Password updated");
		}
		
		if (loggedInUser.isGlobalAdmin()) {
			String editorStr = req.getParameter(FieldName.EDITOR);
			if (editorStr != null) {
				u.setEditor(editorStr.equals("true"));
				u.setEnabled(req.getParameter(FieldName.ENABLED).equals("true"));
				this.userService.updateProtected(u);
				resp.addMessage("Protected attributes updated");
			}
		}
		
		String msgFormat = isNew ? "New user '%s' created" : "User '%s' updated";
		resp.addMessage(String.format(msgFormat, u.getAlias()));
		
		/*
		// IFF logged-in user has been update THEN replace user object in the session
		if (loggedInUser.getId().equals(u.getId())) {
			req.getSession().setAttribute(AttrName.USER, u);
			resp.addMessage("Session updated");
		}
		*/
		
		return resp; 
	}
	
	@RequestMapping(value="/user/delete", method=RequestMethod.POST, produces="application/json")
	@ResponseBody
	public RestResponse deleteUser(HttpServletRequest req) throws Exception {
		
		RestResponse resp = new RestResponse();
		User loggedInUser = getUser(req);
		
		if (! loggedInUser.isGlobalAdmin()) {
			return resp.setError(true).addMessage("No authority to delete users");
		}
		
		Long userId = Long.valueOf(req.getParameter("userId"));
		this.userService.delete(userId);
		
		return resp.addMessage("User deleted");
	}
	
	
	@RequestMapping(value="/user/roles/save", method=RequestMethod.POST, produces="application/json")
	@ResponseBody
	public RestResponse rolesUpdate(HttpServletRequest req) throws Exception {
		
		RestResponse resp = checkAccessCredentials(req, "No authority to update user roles");
		if (resp.isError()) {return resp;}
				
		// First update names, addresses, etc.
		Long siteId = Long.valueOf(req.getParameter("siteId"));
		Long targetUserId = Long.valueOf(req.getParameter("userId"));
		User u = this.userService.get(targetUserId);
		
		if (u == null) {
			return resp.setError(true).addMessage("No such user");
		}

		u.replaceRoles(siteId, req.getParameter("rolesStr"));
		this.userService.saveRoles(u, siteId);
		
		return resp.addMessage("Roles updated");
	}

	@RequestMapping(value="/access/rule/get", method=RequestMethod.POST, produces="application/json")
	@ResponseBody
	public RestResponse rulesGet(HttpServletRequest req) throws Exception {
		
		RestResponse resp = checkAccessCredentials(req, "No authority to retrieve access rules");
		if (resp.isError()) {return resp;}
				
		// First update names, addresses, etc.
		Long siteId = Long.valueOf(req.getParameter("siteId"));
		String mode = req.getParameter("mode");
		boolean excludeDisabled = false;
		
		List<AccessRule> rules = mode.equals("r") ? 
				this.accessService.getReadable(siteId, excludeDisabled) : 
					this.accessService.getWriteable(siteId, excludeDisabled);
		
		rules.add(new AccessRule().setId(0L));
		
		return resp.addMessage("Roles retrieved").setData(rules);
	}

	@RequestMapping(value="/access/rule/save", method=RequestMethod.POST, produces="application/json")
	@ResponseBody
	public RestResponse saveRule(HttpServletRequest req) throws Exception {
 		
		RestResponse resp = checkAccessCredentials(req, "No authority to update access rules");
		if (resp.isError()) {return resp;}

		Long ruleId = Long.valueOf(req.getParameter("ruleId"));
		
		//  This ensures targetUser is not null, and has an id of 0 if new
		AccessRule rule = this.accessService.get(ruleId);
		boolean isNew = rule == null;
		if (isNew) {
			rule = new AccessRule().setOrdering(999);
		}
				
		// First update names, addresses, etc.
		rule.setSiteId(Long.valueOf(req.getParameter("siteId")));
		rule.setMode(req.getParameter("mode"));
		rule.setName(req.getParameter("name"));
		rule.setTagPattern(req.getParameter("tagPattern"));
		rule.setTypePattern(req.getParameter("typePattern"));
		rule.setTemplatePattern(req.getParameter("templatePattern"));
		rule.setItemPathPattern(req.getParameter("itemPathPattern"));
		rule.setOwnerIdPattern(req.getParameter("ownerIdPattern"));
		rule.setRolePattern(req.getParameter("rolePattern"));
		rule.setEnabled(req.getParameter("mode").equals("true"));
		rule.setAccess(Integer.valueOf(req.getParameter("access")));
		//rule.setOrdering(Integer.valueOf(req.getParameter("ordering")));
		
		if (! rule.isDefined4Insert()) {
			resp.setError(true).addMessage("Rule NOT saved - missing data");
			return resp;
		}
		
		this.accessService.save(rule);
		
		String msgFormat = isNew ? "New rule '%s' created" : "Rule '%s' updated";
		resp.addMessage(String.format(msgFormat, rule.getName()));
				
		return resp; 
	}
	
	@RequestMapping(value="/access/rule/delete", method=RequestMethod.POST, produces="application/json")
	@ResponseBody
	public RestResponse deleteRule(HttpServletRequest req) throws Exception {
		
		RestResponse resp = checkAccessCredentials(req, "No authority to delete access rules");
		if (resp.isError()) {return resp;}
		
		Long ruleId = Long.valueOf(req.getParameter("ruleId"));
		this.accessService.delete(ruleId);
		return resp.addMessage("Rule deleted");
	}
	
	@RequestMapping(value="/access/rule/reorder", method=RequestMethod.POST, produces="application/json")
	@ResponseBody
	public RestResponse reorderRule(HttpServletRequest req) throws Exception {
		
		RestResponse resp = checkAccessCredentials(req, "No authority to reorder access rules");
		if (resp.isError()) {return resp;}
		
		String[] ruleIds = req.getParameter("ruleIds").split(",");
		int order = 0;
		
		for (String idStr : ruleIds) {
			this.accessService.reorder(Long.valueOf(idStr), order);
			order ++;
		}
		
		return resp.addMessage("Rules reordered");
	}
	
	private RestResponse checkAccessCredentials(HttpServletRequest req, String failMessage) {

		RestResponse resp = new RestResponse();
		User loggedInUser = getUser(req);
		
		if (! loggedInUser.isGlobalAdmin()) {
			resp.setError(true).addMessage(failMessage);
		}

		return resp;
	}
	

}
