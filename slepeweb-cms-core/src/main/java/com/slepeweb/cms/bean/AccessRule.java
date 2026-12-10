package com.slepeweb.cms.bean;

import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

public class AccessRule extends CmsBean {

	private static final long serialVersionUID = 3525217730680353953L;
	private Long id, siteId;
	private String name, mode, tagPattern, typePattern, templatePattern, itemPathPattern, ownerIdPattern, rolePattern;
	private boolean enabled;
	private int access, ordering;

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		append("id", String.valueOf(this.id), sb);
		append("name", this.name, sb);
		append("itemtype", this.typePattern, sb);
		append("template", this.templatePattern, sb);
		append("tag", this.tagPattern, sb);
		append("ownerId", this.ownerIdPattern, sb);
		append("itemPath", this.itemPathPattern, sb);
		append("role2access", this.rolePattern, sb);
		append("action", String.valueOf(this.access), sb);
		return sb.toString();
	}
	
	private void append(String name, String value, StringBuilder sb) {
		if (StringUtils.isNotBlank(name)) {
			if (sb.length() > 0) {
				sb.append(", ");
			}
			sb.append(name).append(": ").append(value);
		}
	}
	
	@Override
	public AccessRule save() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void delete() {
		// TODO Auto-generated method stub

	}

	@Override
	public Long getId() {
		return this.id;
	}

	public AccessRule setId(Long id) {
		this.id = id;
		return this;
	}

	@Override
	public boolean isDefined4Insert() {
		return StringUtils.isNotBlank(this.name);
	}

	@Override
	public void assimilate(Object obj) {
		AccessRule r = (AccessRule) obj;
		setMode(r.getMode());
		setName(r.getName());
		setTagPattern(r.getTagPattern());
		setTypePattern(r.getTypePattern());
		setTemplatePattern(r.getTemplatePattern());
		setItemPathPattern(r.getItemPathPattern());
		setOwnerIdPattern(r.getOwnerIdPattern());
		setRolePattern(r.getRolePattern());
		setEnabled(r.isEnabled());
		setAccess(r.getAccess());
		setOrdering(r.getOrdering());
	}
	
	/*
	 * Example regex patterns:
	 * 
	 * 	1) Match IFF test string does NOT contain complete word 'foo' OR 'bar':
	 * 			^(?!.*?\bfoo|bar\b).*$
	 * 
	 * 		Notes:
	 * 			^		Regexp must address the complete test string, ie from ^ to $
	 * 			?!		Keyword to indicate regexp is negated
	 * 			\b		Word boundaries
	 */


	
	private String negateIf(String p) {
		if (StringUtils.isNotBlank(p) && p.length() > 1 && p.startsWith("!")) {
			return "^(?!.*?\\b" + p.substring(1) + "\\b).*$";
		}
		
		return p;
	}

	public String getMode() {
		return mode;
	}

	public AccessRule setMode(String mode) {
		this.mode = mode;
		return this;
	}

	public String getName() {
		return name;
	}

	public AccessRule setName(String name) {
		this.name = name;
		return this;
	}

	public Long getSiteId() {
		return siteId;
	}

	public AccessRule setSiteId(Long l) {
		this.siteId = l;
		return this;
	}

	public String getRolePattern() {
		return negateIf(rolePattern);
	}

	public AccessRule setOwnerIdPattern(String pattern) {
		this.ownerIdPattern = pattern;
		return this;
	}

	public String getOwnerIdPattern() {
		return negateIf(ownerIdPattern);
	}

	public AccessRule setRolePattern(String pattern) {
		this.rolePattern = pattern;
		return this;
	}

	public String getTagPattern() {
		return negateIf(tagPattern);
	}

	public AccessRule setTagPattern(String pattern) {
		this.tagPattern = pattern;
		return this;
	}

	public String getTypePattern() {
		return negateIf(typePattern);
	}

	public AccessRule setTypePattern(String pattern) {
		this.typePattern = pattern;
		return this;
	}

	public String getTemplatePattern() {
		return negateIf(templatePattern);
	}

	public AccessRule setTemplatePattern(String pattern) {
		this.templatePattern = pattern;
		return this;
	}

	public String getItemPathPattern() {
		return negateIf(itemPathPattern);
	}

	public AccessRule setItemPathPattern(String pattern) {
		this.itemPathPattern = pattern;
		return this;
	}

	public int getAccess() {
		return access;
	}

	public AccessRule setAccess(int action) {
		this.access = action;
		return this;
	}

	public int getOrdering() {
		return ordering;
	}

	public AccessRule setOrdering(int ordering) {
		this.ordering = ordering;
		return this;
	}

	public boolean givesAccess() {
		return this.access == 1 || this.access == 0;
	}

	public boolean considerNextRule() {
		return this.access == 0;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public AccessRule setEnabled(boolean enabled) {
		this.enabled = enabled;
		return this;
	}

	@Override
	public int hashCode() {
		return Objects.hash(Integer.valueOf(access), Boolean.valueOf(enabled), itemPathPattern, mode, name,
				Integer.valueOf(ordering), ownerIdPattern, rolePattern, siteId, tagPattern, templatePattern,
				typePattern);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		AccessRule other = (AccessRule) obj;
		return access == other.access && enabled == other.enabled
				&& Objects.equals(itemPathPattern, other.itemPathPattern) && Objects.equals(mode, other.mode)
				&& Objects.equals(name, other.name) && ordering == other.ordering
				&& Objects.equals(ownerIdPattern, other.ownerIdPattern)
				&& Objects.equals(rolePattern, other.rolePattern) && Objects.equals(siteId, other.siteId)
				&& Objects.equals(tagPattern, other.tagPattern)
				&& Objects.equals(templatePattern, other.templatePattern)
				&& Objects.equals(typePattern, other.typePattern);
	}

}
