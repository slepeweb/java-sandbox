package com.slepeweb.cms.bean.json;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.slepeweb.cms.bean.User;

public class User4Json {
	
	private Long id;
	private String alias, firstName, lastName, email, phone, password, qandA, secret;
	private boolean enabled, loggedIn, editor;
	private Map<Long, List<String>> roles;

	public User4Json(User u) {
		if (u == null) {
			return;
		}
		
		this.id = u.getId();
		this.alias = u.getAlias();
		this.firstName = u.getFirstName();
		this.lastName = u.getLastName();
		this.email = u.getEmail();
		this.phone = u.getPhone();
		this.password = u.getPassword();
		this.editor = u.isEditor();
		this.enabled = u.isEnabled();
		this.qandA = u.getQandA();
		this.secret = u.getSecret();
		
		// Caution: the 'roles' property on 'u' must be set by the caller of this method
		this.roles = u.getRolesMap();
	}
	

	@Override
	public String toString() {
		return getAlias();
	}
	
	public User4Json setId(Long id) {
		this.id = id;
		return this;
	}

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

	public String getFullNameReversed() {
		// Actually, first and last names are mandatory, so ...
		return String.format("%s, %s", this.lastName, this.firstName);
	}

	public User4Json setLastName(String name) {
		this.lastName = name;
		return this;
	}

	public String getPassword() {
		return password;
	}

	public User4Json setPassword(String password) {
		this.password = password;
		return this;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public User4Json setEnabled(boolean enabled) {
		this.enabled = enabled;
		return this;
	}

	public List<String> getRoles(Long siteId) {
		if (this.roles == null) {
			this.roles = new HashMap<Long, List<String>>();
		}
		
		return this.roles.get(siteId);
	}

	public boolean hasRole(Long siteId, String role) {
		List<String> roles = getRoles(siteId);
		return roles != null && roles.contains(role);
	}

	public String getFirstName() {
		return firstName;
	}

	public User4Json setFirstName(String name) {
		this.firstName = name;
		return this;
	}

	public String getAlias() {
		return alias;
	}

	public User4Json setAlias(String alias) {
		this.alias = alias;
		return this;
	}

	public boolean isLoggedIn() {
		return loggedIn;
	}

	public User4Json setLoggedIn(boolean loggedIn) {
		this.loggedIn = loggedIn;
		return this;
	}

	public String getQandA() {
		return qandA;
	}

	public User4Json setQandA(String qanda) {
		this.qandA = qanda;
		return this;
	}

	public String getSecret() {
		return secret;
	}

	public User4Json setSecret(String secret) {
		this.secret = secret;
		return this;
	}

	public String getEmail() {
		return email;
	}

	public User4Json setEmail(String email) {
		this.email = email;
		return this;
	}

	public String getPhone() {
		return phone;
	}

	public User4Json setPhone(String phone) {
		this.phone = phone;
		return this;
	}

	public boolean isEditor() {
		return editor;
	}

	public User4Json setEditor(boolean editor) {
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
		User4Json other = (User4Json) obj;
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
