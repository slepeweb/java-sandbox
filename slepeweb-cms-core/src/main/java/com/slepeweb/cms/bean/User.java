package com.slepeweb.cms.bean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.slepeweb.cms.except.ResourceException;

public class User extends CmsBean {
	
	private static final long serialVersionUID = 1L;
	
	// User roles
	public static final String VISITOR = "visitor";
	public static final String EDITOR = "editor";
	public static final String ADMIN = "admin";
	public static final String GLOBAL_ADMIN = "globaladmin";
	
	private Long id;
	private String alias, firstName, lastName, email, phone, password, qandA, secret;
	private boolean enabled, loggedIn, editor;
	private Map<Long, List<String>> roles;
	
	public void assimilate(Object obj) {
		if (obj instanceof User) {
			User u = (User) obj;
			setAlias(u.getAlias());
			setFirstName(u.getFirstName());
			setLastName(u.getLastName());
			setEmail(u.getEmail());
			setPhone(u.getPhone());
			setPassword(u.getPassword());
			setEditor(u.isEditor());
			setEnabled(u.isEnabled());
			setQandA(u.getQandA());
			setSecret(u.getSecret());
		}
	}
	
	public boolean isDefined4Insert() {
		return 
			StringUtils.isNotBlank(getAlias()) &&
			StringUtils.isNotBlank(getFirstName()) &&
			StringUtils.isNotBlank(getLastName()) &&
			StringUtils.isNotBlank(getEmail());
	}
	
	@Override
	protected CmsBean save() throws ResourceException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected void delete() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String toString() {
		return getEmail();
	}
	
	public boolean isNew() {
		return getId().equals(0L);
	}
	
	public boolean isGlobalAdmin() {
		return hasRole(-1L, GLOBAL_ADMIN);
	}
	
	public boolean isAdmin(Long siteId) {
		return isGlobalAdmin() || hasRole(siteId, ADMIN);
	}
	
	public User setId(Long id) {
		this.id = id;
		return this;
	}

	@Override
	public Long getId() {
		return id;
	}

	public String getLastName() {
		return lastName;
	}

	public String getFullName() {
		StringBuilder sb = new StringBuilder();
		if (this.firstName != null) {
			sb.append(this.firstName).append(" ");
		}
		if (this.lastName != null) {
			sb.append(this.lastName);
		}
		
		return sb.toString().trim();
	}

	public User setLastName(String name) {
		this.lastName = name;
		return this;
	}

	public String getPassword() {
		return password;
	}

	public User setPassword(String password) {
		this.password = password;
		return this;
	}

	public Boolean isEnabled() {
		return enabled;
	}

	public User setEnabled(Boolean enabled) {
		this.enabled = enabled;
		return this;
	}
	
	public Map<Long, List<String>> getRolesMap() {
		return this.roles;
	}

	public List<String> getRoles(Long siteId) {
		if (this.roles == null) {
			this.roles = new HashMap<Long, List<String>>();
		}
		
		List<String> r = this.roles.get(siteId);
		if (r == null) {
			r = getCmsService().getUserService().getRoles(getId(), siteId);
			this.roles.put(siteId, r);
		}
		
		return r;
	}
	
	public void replaceRoles(Long siteId, String str) {
		if (this.roles == null) {
			this.roles = new HashMap<Long, List<String>>();
		}
		
		List<String> list = new ArrayList<String>();
		this.roles.put(siteId,  list);
		
		for (String s : str.split("[\\r\\n]")) {
			list.add(s);
		}
	}

	public boolean hasRole(Long siteId, String role) {
		List<String> roles = getRoles(siteId);
		return roles != null && roles.contains(role);
	}

	public User addRole(Long siteId, String r) {
		getRoles(siteId).add(r);
		return this;
	}
	
	public String getFirstName() {
		return firstName;
	}

	public User setFirstName(String name) {
		this.firstName = name;
		return this;
	}

	public String getAlias() {
		return alias;
	}

	public User setAlias(String alias) {
		this.alias = alias;
		return this;
	}

	public boolean isLoggedIn() {
		return loggedIn;
	}

	public User setLoggedIn(boolean loggedIn) {
		this.loggedIn = loggedIn;
		return this;
	}

	public String getQandA() {
		return qandA;
	}

	public User setQandA(String qanda) {
		this.qandA = qanda;
		return this;
	}

	public String getSecret() {
		return secret;
	}

	public User setSecret(String secret) {
		this.secret = secret;
		return this;
	}

	public String getEmail() {
		return email;
	}

	public User setEmail(String email) {
		this.email = email;
		return this;
	}

	public String getPhone() {
		return phone;
	}

	public User setPhone(String phone) {
		this.phone = phone;
		return this;
	}

	public Boolean isEditor() {
		return editor;
	}

	public User setEditor(Boolean editor) {
		this.editor = editor;
		return this;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (editor ? 1231 : 1237);
		result = prime * result + ((alias == null) ? 0 : alias.hashCode());
		result = prime * result + ((email == null) ? 0 : email.hashCode());
		result = prime * result + ((firstName == null) ? 0 : firstName.hashCode());
		result = prime * result + ((lastName == null) ? 0 : lastName.hashCode());
		result = prime * result + ((password == null) ? 0 : password.hashCode());
		result = prime * result + ((phone == null) ? 0 : phone.hashCode());
		result = prime * result + ((qandA == null) ? 0 : qandA.hashCode());
		result = prime * result + ((secret == null) ? 0 : secret.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		User other = (User) obj;
		if (editor != other.editor)
			return false;
		if (alias == null) {
			if (other.alias != null)
				return false;
		} else if (!alias.equals(other.alias))
			return false;
		if (email == null) {
			if (other.email != null)
				return false;
		} else if (!email.equals(other.email))
			return false;
		if (firstName == null) {
			if (other.firstName != null)
				return false;
		} else if (!firstName.equals(other.firstName))
			return false;
		if (lastName == null) {
			if (other.lastName != null)
				return false;
		} else if (!lastName.equals(other.lastName))
			return false;
		if (password == null) {
			if (other.password != null)
				return false;
		} else if (!password.equals(other.password))
			return false;
		if (phone == null) {
			if (other.phone != null)
				return false;
		} else if (!phone.equals(other.phone))
			return false;

		if (qandA == null) {
			if (other.qandA != null)
				return false;
		} else if (!qandA.equals(other.qandA))
			return false;

		if (secret == null) {
			if (other.secret != null)
				return false;
		} else if (!secret.equals(other.secret))
			return false;
		return true;
	}

}
