package com.slepeweb.cms.bean.json;

import com.slepeweb.cms.bean.Site;

public class Site4Json {
	private String name, shortname;
	private Long id;
	
	public Site4Json(Site s) {
		this.name = s.getName();
		this.shortname = s.getShortname();
		this.id = s.getId();
	}
	
	public String getName() {
		return name;
	}
	
	public Site4Json setName(String name) {
		this.name = name;
		return this;
	}
	
	public String getShortname() {
		return shortname;
	}
	
	public Site4Json setShortname(String shortname) {
		this.shortname = shortname;
		return this;
	}
	
	public Long getId() {
		return id;
	}
	
	public Site4Json setId(Long id) {
		this.id = id;
		return this;
	}
}
