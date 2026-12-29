package com.slepeweb.site.servlet;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.ui.ModelMap;

import com.slepeweb.cms.bean.Host;
import com.slepeweb.cms.bean.Item;
import com.slepeweb.cms.bean.ItemIdentifier;
import com.slepeweb.cms.bean.RequestPack;
import com.slepeweb.cms.bean.Site;
import com.slepeweb.cms.bean.SiteConfigCache;
import com.slepeweb.cms.bean.StringWrapper;
import com.slepeweb.cms.bean.Template;
import com.slepeweb.cms.component.BadActorMonitor;
import com.slepeweb.cms.component.BadActorMonitor.BadActorRecord;
import com.slepeweb.cms.constant.AttrName;
import com.slepeweb.cms.constant.FieldName;
import com.slepeweb.cms.constant.SiteConfigKey;
import com.slepeweb.cms.service.CmsService;
import com.slepeweb.cms.service.ItemService;
import com.slepeweb.cms.utils.CmsUtil;
import com.slepeweb.cms.utils.LogUtil;
import com.slepeweb.common.util.HttpUtil;
import com.slepeweb.site.service.SiteCookieService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/*
 * An IMPORTANT NOTE regarding http redirection. Claude says:
 * sendRedirect(String) sends a 302 Found, and for historical reasons browsers (and most HTTP clients) 
 * turn a redirected POST into a GET and drop the body. To keep the method and body, 
 * send 307 Temporary Redirect or 308 Permanent Redirect instead.
 * 
 * TODO: On Tomcat 11, you can retain the POST intent by using: 
 * response.sendRedirect(target, HttpServletResponse.SC_TEMPORARY_REDIRECT);
 * 
 * or:
 * response.sendRedirect(target, HttpServletResponse.SC_PERMANENT_REDIRECT);
 * 
 * the latter variant makes the request cacheable.
 * 
 * At the time of writing, we are running Tomcat 10.1.
 */
@Component
public class CmsDeliveryServlet {
	private static Logger LOG = Logger.getLogger(CmsDeliveryServlet.class);
	
	private long defaultPrivateCacheTime, defaultPublicCacheTime;
	private static Pattern PATH_PATTERN_A = CmsUtil.MINIPATH_PATTERN;		// Pattern.compile("^(/(\\w\\w))?/\\$_(\\d+)$");
	private static Pattern PATH_PATTERN_B = Pattern.compile("^(/(\\w\\w))?(/.*?)$");
	
	@Autowired private CmsService cmsService;
	@Autowired private ItemService itemService;
	@Autowired private SiteConfigCache siteConfigCache;
	@Autowired private SiteCookieService siteCookieService;
	@Autowired private BadActorMonitor badActorMonitor;

	private Item identifyItem(RequestPack r) {
		Item i = null;
		String language = null;
		Site site = r.getSite();
		String requestPath = getRequestPath(r.getHttpRequest());
		r.setRequestPath(requestPath);	
		
		/*
		 *  PATH_PATTERN_A is used in requests for items by their origid, in the form of a 'minipath',
		 *  such as '/$_4023'. This is particularly useful when the item belongs to a 'foreign' site, 
		 *  enabling 'this' site to render it. Minipaths are also useful when you want to create a link
		 *  in the body of some content, and you don't want that link to break should the item get moved.
		 */
		Matcher m = PATH_PATTERN_A.matcher(requestPath);
		
		if (m.matches()) {
			language = m.group(2);
			i = this.itemService.getItemByOriginalId(Long.valueOf(m.group(3)));
			r.setMiniPath(true);
		}
		else {
			m = PATH_PATTERN_B.matcher(requestPath);
			
			if (m.matches()) {				
				language = m.group(2);
				String itemPath = m.group(3);
				
				if (site != null) {
					if (! site.isMultilingual()) {
						itemPath = m.group(0);
					}
					i = site.getItem(itemPath);
				}
					
				r.setItemPath(itemPath);
			}
		}
		
		if (i != null) {
			r.setLanguage(language == null ? i.getSite().getLanguage() : language);
			i.setRequestPack(r);
			
			r.getHttpRequest().setAttribute(AttrName.ITEM, i);
			r.getHttpRequest().setAttribute(AttrName.SITE, site);
		}

		return i;
	}
	
	private String composeRequestPath(Site s, String siteConfigKey, String dflt, String language) {
		String path = this.siteConfigCache.getValue(s.getId(), siteConfigKey, dflt);		
		if (! s.isMultilingual()) {
			return path;
		}
		
		return String.format("/%s%s", language, path);
	}
	
	private boolean isBlacklisted(HttpServletRequest req) {
		String path = getRequestPath(req);
		String agent = req.getHeader("user-agent");
		
		/* 
		 * PUZZLED: On dev, request for 'favicon.ico' doesn't reach this method!
		 */
		if (path.matches("^/(favicon.ico|robots.txt)")) {
			return true;
		}
		
		if (req.getServerName().equals("localhost")) {
			return true;
		}
		
		if (agent.matches("^.*?(l9explore|paloaltonetworks|OAI-SearchBot|Go-http-client).*$")) {
			return true;
		}

		return false;
	}
	
	/*
	 * Check there are no bad marks in the register against the IP address making this request.
	 * We are monitoring excessive:
	 * a) login failures
	 * b) 404 errors
	 */
	private boolean roguesRedirected(HttpServletResponse res, String ipAddress) throws IOException {

		if (ipAddress == null) {
			res.sendError(HttpServletResponse.SC_UNAUTHORIZED);
			return true;
		}
		
		// Ignore failed requests from this server
		if (ipAddress.equals("127.0.0.1")) {
			return false;
		}
		
		this.badActorMonitor.removeStaleEntries();
		BadActorRecord rec = this.badActorMonitor.getRecord(ipAddress);
		
		/* 
		 * Check request is not from a rogue actor. These are users who have either 
		 * a) repeatedly failed to login to secured sites, or
		 * b) requested invalid item paths, typically when probing urls
		 * 
		 */
		if (rec != null) {
			if (rec.isTooManyLoginFailures()) {
				res.sendError(HttpServletResponse.SC_UNAUTHORIZED);
				return true;
			}
			else if (rec.isTooManyProbingFailures()) {
				res.sendError(HttpServletResponse.SC_NOT_FOUND);
				return true;
			}
		}

		return false;
	}
	
	public void doPost(HttpServletRequest req, HttpServletResponse res, ModelMap model) throws Exception {
		doGet(req, res, model);
	}
	
	public void doGet(HttpServletRequest req, HttpServletResponse res, ModelMap model) throws Exception {
		
		String ipAddress = HttpUtil.getForwardedIp(req);
		
		// Filter out blacklisted urls, including favicon.ico
		if (isBlacklisted(req)) {
			return;
		}
		
		// Filter out dodgy requests, typically from hackers probing weaknesses
		if (roguesRedirected(res, ipAddress)) {
			return;
		}
		
		/* 
		 * getSite() determines the site based on the supplied hostname and port. If these values are
		 * not registered in the host table, getSite() will return null.
		 */
		Site site = getSite(req);
		if (site == null) {
			return;
		}
		
		/*
		 *  Every request that gets this far should identify an item in the CMS (see isBlacklisted()).
		 *  NOTE: identifyItem() updates the RequestPack object.
		 */
		RequestPack r = new RequestPack(req).setSite(site);
		Item item = identifyItem(r);
		if (item == null) {
			this.badActorMonitor.registerProbingFailure(ipAddress);
			
			String notfoundPath = composeRequestPath(site, SiteConfigKey.NOTFOUND_PATH, "/notfound", r.getLanguage());
			if (! r.getRequestPath().equals(notfoundPath)) {
				res.sendRedirect(notfoundPath);
			}
			return;
		}
		
		/*
		 * If this is a request for a page using a minipath, and the item in question belongs to the same site as
		 * indicated by the hostname for this request, then redirect the request so that,
		 * rather than displaying the minipath in the browser url, we'll show the item url instead.
		 */
		// Avoid displaying minipaths, if possible, by redirecting requests
		if (r.isMiniPath() && r.getSite().getId().equals(item.getSite().getId())) {
			res.sendRedirect(item.getUrl() + r.getQueryString());
			return;
		}
		
		/*
		 * If this is a request for a page on a secured site using a minipath, and the item in question belongs 
		 * to  A DIFFERENT site to the one indicated by the hostname for this request, then a passkey would be required
		 * before we could continue processing the request, enabling a login to be performed on the OTHER site.
		 */
		if (
				item.getSite().isSecured() &&
				item.isPage() && 
				r.isMiniPath() &&
				r.hasPasskey()) {
			
			/*
			 * Add a passkey to the url, and specify the delivery host for the site that this item belongs to,
			 * before redirecting to the modified item url.
			 */
			String url = String.format("//%s%s?_passkey=%s", 
					item.getSite().getDeliveryHost().getNameAndPort(), item.getUrl(), r.getPasskey().encode());
			
			res.sendRedirect(url);
			return;
		}

		/*
		 *  Redirect request to login page if:
		 *  - item is on a secured site AND user is not logged in AND no passkey provided on the url
		 *  OR
		 *  - the logged-in user does not have access to item. 
		 *  
		 *  If a passkey IS provided on the url, AND it is valid, the user is logged-in to the site
		 *  by this accessibility check.
		 */
		if (! item.isAccessible()) {
			// Site access rules deny access to this user, AND no suitable passkey provided.
			// So, redirect to login page, UNLESS this IS a request for the login page.
			String loginUrl = getLoginRedirectionUrl(item, req);
			if (loginUrl != null) {
				res.sendRedirect(loginUrl);
				return;
			}
		}
		
		String view = req.getParameter("view");		
		String springTemplatePath = updateControllerIf(item, view);
		
		long requestTime = System.currentTimeMillis();
		req.getSession().setAttribute(AttrName.LAST_INTERACTION, requestTime);
		
		long ifModifiedSince = getDateHeader(req, "If-Modified-Since");

		if (isCacheable(item) && isFresh(item, requestTime, ifModifiedSince, req.getMethod())) {
			res.sendError(HttpServletResponse.SC_NOT_MODIFIED);
		}
		else {
			setCacheHeaders(item, requestTime, res);
			
			if (item.getType().isMedia()) {
				LOG.debug(LogUtil.compose("Streaming binary content ...", item));
				String mediaType = view != null && view.equals("thumbnail") ? 
						"jpg" : item.getType().getShortMimeType();
				String servletPath = String.format("/stream/item/%s", mediaType);
				req.getRequestDispatcher(servletPath).forward(req, res);
			}
			else {
				res.setContentType("text/html;charset=utf-8");
				res.setCharacterEncoding("utf-8");
				
				if (springTemplatePath != null) {
					LOG.debug(LogUtil.compose("Forwarding request to template", springTemplatePath));
					req.getRequestDispatcher(springTemplatePath).forward(req, res);
				}
				else {
					LOG.error(LogUtil.compose("Item has no template", item));
					res.sendError(HttpServletResponse.SC_NOT_FOUND);
				}
			}
		}
	}
	
	private String getLoginRedirectionUrl(Item item, HttpServletRequest req) {

		String loginPath = composeRequestPath(item.getSite(), SiteConfigKey.LOGIN_PATH, "/login", item.getLanguage());
		
		if (! (item.getMiniPath().equals(loginPath) || item.getPath().equals(SiteConfigKey.LOGIN_PATH))) {
			// On successful login, redirect to original target page UNLESS target was the homepage
			String redirectUrl = item.getUrl();
			
			if (item.isRoot()) {
				// Redirect to latest breadcrumb on successful login
				ItemIdentifier id = this.siteCookieService.getLatestBreadcrumb(item.getSite(), req);
				redirectUrl = id != null ? id.getPath() : "/";
			}

			LOG.debug(String.format("Item [%s] is not accessible - redirecting to %s, then on successful login to %s", 
					item.getUrl(), loginPath, redirectUrl));
			
			return String.format("%s?redirectPath=%s", loginPath, redirectUrl);
		}
		
		return null;
	}
	
	private String updateControllerIf(Item i, String view) {
		Template tmplt = i.getTemplate();
		if (tmplt != null) {
			if (StringUtils.isNotBlank(view)) {
				tmplt.setController(tmplt.getController() + "/" + view);
			}
			return tmplt.getController();
		}
		return null;
	}
	
	private long zeroMillis(long millis) {
		return (millis / 1000) * 1000;
	}

	private boolean isFresh(Item i, long requestTime, long ifModifiedSince, String method) {
		boolean flag = false;
		boolean isMedia = i.getType().isMedia();
		long ttl = 0L;
		
		if (ifModifiedSince != -1L && ("GET".equals(method) || "HEAD".equals(method))) {
			requestTime = zeroMillis(requestTime);
			
			if (isMedia) {
				long lastModified = i.getDateUpdated().getTime();				
				flag = lastModified <= ifModifiedSince && 
						ifModifiedSince <= requestTime;
				LOG.trace(String.format("Media> isFresh: %s, lastModified: %d, ifModifiedSince: %d, requestTime: %d", 
						flag, lastModified, ifModifiedSince, requestTime));
			}
			
			/* 
			 * Pages will always be deemed to be stale. The browser typically caches pages for 10 minutes,
			 * so this servlet will only come into play when the page is removed from the cache.
			 */
			flag = false;
		}
		
		StringBuilder sb = new StringBuilder("Content [%s] is ").append(flag ? "fresh" : "stale");
		if (! isMedia) {
			sb.append(" (%d secs to live)");
			LOG.debug(String.format(sb.toString(), i.getPath(), ttl));
		}
		else {
			LOG.debug(String.format(sb.toString(), i.getPath()));
		}

		return flag;
	}
	
	private Site getSite(HttpServletRequest req) {
		Host h = this.cmsService.getHostService().getHost(req.getServerName(), req.getServerPort());
		if (h != null) {
			return h.getSite();
		}
		
		LOG.warn(String.format("Failed to identify host '%s[:%d]' from request", req.getServerName(), req.getServerPort()));
		return null;
	}

	private String getRequestPath(HttpServletRequest req) {
		String servletPath = req.getServletPath();
		servletPath = (servletPath == null) ? "" : servletPath;

		String pathInfo = req.getPathInfo();
		pathInfo = pathInfo != null ? servletPath + pathInfo : servletPath;
		return pathInfo;
	}
	
	private boolean isCacheable(Item i) {
		return 
				this.cmsService.isDeliveryContext() &&
				i.isPublished() && 
				! i.getFieldValue(FieldName.CACHEABLE, new StringWrapper("yes")).equalsIgnoreCase("no");
	}

	private void setCacheHeaders(Item item, long requestTime, HttpServletResponse res) {

		long lastModified = item.getType().isMedia() ? 
				item.getDateUpdated().getTime() :
				requestTime;
				
		long publicCacheTime, privateCacheTime;
		
		if (! isCacheable(item)) {
			privateCacheTime = publicCacheTime = 0L;
		}
		else {
			privateCacheTime = item.getType().getPrivateCache() * 1000;
			publicCacheTime = item.getType().getPublicCache() * 1000;
		}

		HttpUtil.setCacheHeaders(requestTime, lastModified, privateCacheTime, publicCacheTime, res);
	}
	
	/**
	 * Need this method because IE generates If-modified-since headers of the
	 * form "Fri, 26 May 2000 15:34:20 GMT; length=544" (which I don't think is
	 * valid according to the HTTP RFC) and can cause the date parsing to go
	 * awry.
	 */
	private long getDateHeader(HttpServletRequest req, String header) {
		long failed = -1L;
		String value = req.getHeader(header);
		if (value == null) {
			return failed;
		} else {
			final int firstSemicolon = value.indexOf((int) ';');
			if (firstSemicolon != -1) {
				value = value.substring(0, firstSemicolon);
			}

			try {
				SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.ENGLISH);
				return sdf.parse(value).getTime();
			}
			catch (ParseException e) {
				LOG.error(String.format("Failed to parse date [%s]", value));
			}
			
			return failed;
		}
	}
	
	
	private long toLong(String s) {
		if (StringUtils.isNumeric(s)) {
			return Long.parseLong(s);
		}
		return 0L;
	}

	public long getDefaultPrivateCacheTime() {
		return defaultPrivateCacheTime;
	}

	public void setDefaultPrivateCacheTime(String s) {
		this.defaultPrivateCacheTime = toLong(s);
	}

	public long getDefaultPublicCacheTime() {
		return defaultPublicCacheTime;
	}

	public void setDefaultPublicCacheTime(String s) {
		this.defaultPublicCacheTime = toLong(s);
	}

}
