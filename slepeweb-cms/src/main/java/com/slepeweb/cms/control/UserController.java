package com.slepeweb.cms.control;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.StandardPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;

import com.slepeweb.cms.bean.QandAList;
import com.slepeweb.cms.bean.SiteConfigCache;
import com.slepeweb.cms.bean.User;
import com.slepeweb.cms.constant.SiteConfigKey;
import com.slepeweb.cms.except.ResourceException;
import com.slepeweb.cms.service.CmsService;
import com.slepeweb.cms.service.QandAService;
import com.slepeweb.cms.service.UserService;
import com.slepeweb.common.service.SendMailService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/user")
public class UserController extends BaseController {
	
	private static Logger LOG = Logger.getLogger(UserController.class);
	
	@Autowired private CmsService cmsService;
	@Autowired private QandAService qandAService;
	@Autowired private UserService userService;
	@Autowired private SendMailService sendMailService;
	@Autowired private SiteConfigCache siteConfigCache;
	
		
	@RequestMapping(value="/forgot/password")
	public String forgotPassword(
			HttpServletRequest req,
			ModelMap model) throws Exception {
		
		if (req.getMethod().equalsIgnoreCase("post")) {
			
			String email = req.getParameter("email");
			model.addAttribute("_emailSubmitted", email);
			LOG.info(String.format("Forgotten password notification received from '%s' ... ", email));
			
			User dbRecord = this.userService.getByEmail(email);
			
			if (dbRecord != null) {
				// Update 'secret' info for user, and email this to him/her
				User u = updateSecretAndSaveUser(dbRecord);

				String href = String.format("%s%s/user/password/reset?email=%s&code=%s", 
						this.cmsService.getEditorialHost(), req.getContextPath(), u.getEmail(), u.getSecret());
				
				String message = String.format(
						"You have requested a password reset on your account. Please <a href=\"%s\" target=\"_blank\">click here</a> to proceed.", href);
				
				String from = this.siteConfigCache.getValue(0L, "email.sender");
				
				this.sendMailService.sendMail(from, u.getEmail(), u.getFullName(), "Password reset", message);
				
				model.addAttribute("error", false);
				model.addAttribute("msg", "An email is on its way to " + u.getEmail() + " with instructions on what to do next.");
			}
			else {
				model.addAttribute("error", true);
				model.addAttribute("msg", "No such user with email: " + email);
				LOG.error("No such user for password reset request");
			}
		}
		
		return "user/forgotPassword";
	}
	
	private User updateSecretAndSaveUser(User u) {
		StandardPasswordEncoder encoder = new StandardPasswordEncoder();
		String encoded = encoder.encode(u.getEmail());
		u.setSecret(encoded);
		u = this.userService.save(u);
		return u;
	}
	
	@RequestMapping(value="/password/reset")
	public String passwordReset(
			HttpServletRequest req,
			ModelMap model) throws Exception {
		
		QandAList qalStored = null;
		User u = null;
		boolean error = false;
		
		String email = req.getParameter("email");
		String code = req.getParameter("code");
		model.addAttribute("_code", code);
		
		model.addAttribute("completed", false);
		model.addAttribute("error", false);
		
		try {
			if (StringUtils.isBlank(email) || StringUtils.isBlank(code)) {
				throw new ResourceException("Bad request");
			}
			
			u = this.userService.getByEmail(email);
			if (u == null) {
				throw new ResourceException("No such user");
			}
			model.addAttribute("_u", u);
					
			if (! (u.getEmail().equalsIgnoreCase(email) && u.getSecret().equals(code))) {
				throw new ResourceException("Bad user credentials - maybe the link in the email has expired");
			}
			
			qalStored = this.qandAService.getQandAList(u);
			int min = this.siteConfigCache.getIntValue(0L, SiteConfigKey.NUM_QANDA_MIN, 2);
			if (qalStored.getSize() < min) {
				throw new ResourceException("Cannot proceed - insufficient secret information recorded for user");
			}
			model.addAttribute("_qandA", qalStored);
			
		}
		catch (ResourceException e) {
			error = true;
			model.addAttribute("error", error);
			model.addAttribute("msg", e.getMessage());
		}
			
				
		if (error || req.getMethod().equalsIgnoreCase("get")) {
			return "user/passwordResetForm";
		}
		
		// This is a post request
		String password = req.getParameter("password");
		model.addAttribute("_passwordSubmitted", password);
			
		try {
			// NOTE: form doesn't provide the questions - get these from the db
			QandAList qalSubmitted = new QandAList().fillFromRequest(req, qalStored.getSize());
			model.addAttribute("_qandASubmitted", qalSubmitted);
			
			// The questions are not submitted by the form, but instead copied from the db
			for (int i = 0; i < qalStored.getSize(); i++) {
				qalSubmitted.getList().get(i).setQuestion(qalStored.getList().get(i).getQuestion());
			}
			
			if (! qalSubmitted.equals(qalStored)) {
				throw new ResourceException("Failed security checks - please check your answers");
			}
			
			if (StringUtils.isBlank(password)) {				
				throw new ResourceException("No password offered");
			}
			
			updateSecretAndSaveUser(u);			
			model.addAttribute("completed", true);
			model.addAttribute("msg", "Password successfully updated");
		}
		catch (ResourceException e) {
			model.addAttribute("error", true);
			model.addAttribute("msg", e.getMessage());
		}
		
		return "user/passwordResetForm";
	}

}
