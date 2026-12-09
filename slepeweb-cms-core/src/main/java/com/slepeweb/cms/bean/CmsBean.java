package com.slepeweb.cms.bean;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.slepeweb.cms.except.ResourceException;
import com.slepeweb.cms.service.CmsService;
import com.slepeweb.cms.utils.LogUtil;
import com.slepeweb.cms.utils.SpringContext;

@JsonIgnoreProperties({"cmsService"})

public abstract class CmsBean implements Serializable {
	private static final long serialVersionUID = 1L;
	protected static final Long NO_ID = -1L;
	protected transient CmsService cmsService;
	
	protected abstract CmsBean save() throws ResourceException;	
	protected abstract void delete();
	public abstract Long getId();
	protected abstract boolean isDefined4Insert() throws ResourceException;	
	
	// The properties that should be assimilated are those which are specified in the update sql
	protected abstract void assimilate(Object obj);	
	
	protected String compose(String template, Object ... params) {
		return LogUtil.compose(template, params);
	}
	
	protected void setService(CmsService cms) {
		this.cmsService = cms;
	}
	
	protected boolean isServiced() {
		return this.cmsService != null;
	}
	
	public CmsService getCmsService() {
		if (this.cmsService == null) {
			this.cmsService = (CmsService) SpringContext.getApplicationContext().getBean("cmsService");
		}
		return this.cmsService;
	}
	
	public void setCmsService(CmsService cmsService) {
		this.cmsService = cmsService;
	}
	
}
