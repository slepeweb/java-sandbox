package com.slepeweb.cms.component;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.slepeweb.cms.bean.RestResponse;
import com.slepeweb.cms.bean.SiteConfigCache;
import com.slepeweb.cms.service.SiteAccessService;

/*
 * Utility to refresh caches, eg SiteConfigCache and SiteAccess cache.
 * The code was originally written to prevent malicious site visitors from abusing this
 * facility, but while this is no longer considered necessary, that functionality
 * remains in place. This means that any class that calls execute() should first check 
 * the authority of the user.
 */

@Component
public class CacheRefresher {
	
	private static Logger LOG = Logger.getLogger(CacheRefresher.class);
	private static final int RESET_PERIOD_MINUTES = 5;
	
	@Autowired private SiteConfigCache siteConfigCache;
	@Autowired private SiteAccessService siteAccessService;
	
	private int maxRefreshesInPeriod = 2;
	private long periodResetInterval = RESET_PERIOD_MINUTES * 60 * 1000;
	private long periodStart = System.currentTimeMillis();
	private int refreshCount = 0;

	public synchronized RestResponse execute() {
		RestResponse resp = new RestResponse();
		
		long now = System.currentTimeMillis();
		String msg;
		
		if ((now - this.periodStart) > this.periodResetInterval) {
			// Sufficient time has passed to reset monitoring
			this.periodStart = now;
			this.refreshCount = 0;
		}
		else if (this.refreshCount >= this.maxRefreshesInPeriod) {
			// We are within a monitoring session, and the number of refreshes has hit the max
			LOG.warn(msg = String.format("Too many cache-refresh requests in a %d minute period - Ignored", RESET_PERIOD_MINUTES));
			return resp.setError(true).addMessage(msg);
		}
		
		this.refreshCount++;
		this.siteConfigCache.forceCacheRefresh();
		this.siteAccessService.forceCacheRefresh();
		return resp.addMessage("Caches refreshed in Content Editor - now consider the Content Delivery App");
	}
}
