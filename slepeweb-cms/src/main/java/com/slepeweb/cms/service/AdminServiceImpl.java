package com.slepeweb.cms.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.slepeweb.cms.bean.RestResponse;
import com.slepeweb.cms.bean.User;
import com.slepeweb.cms.control.AdminController.AdminUserSavePack;

/*
 * Some admin functions require multiple db updates in the same db transaction, and
 * either all should successfully execute without exceptions being raised, or none.
 * This is the purpose of this service, to deal with such cases.
 */

@Service
public class AdminServiceImpl implements AdminService {
	
	@Autowired private UserService userService;
	
	public void saveUser(AdminUserSavePack pack) {

		User u = pack.u();
		RestResponse resp = pack.resp();
		
		if (pack.userIsNew()) {
			this.userService.save(u);
		}
		else {
			/*
			 * Either all db updates succeed without exceptions, or none
			 */
			this.userService.updateCore(u);
			
			if (pack.updatePassword()) {
				this.userService.updatePassword(u);
				resp.addMessage("Password updated");
			}
			
			if (pack.updateProtected()) {
				this.userService.updateProtected(u);
				resp.addMessage("Protected attributes updated");
			}
		}
						
		String msgFormat = pack.userIsNew() ? "New user '%s' created" : "User '%s' updated";
		resp.addMessage(String.format(msgFormat, u.getAlias()));
	}
}
