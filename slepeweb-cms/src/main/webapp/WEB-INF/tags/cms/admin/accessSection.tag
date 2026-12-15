<%@ tag %><%@ include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>
        
<cms:debug><!-- tags/cms/admin/accessSection.tag --></cms:debug>

<h1>User access admin 
	<span class="action-icon"><i id="cache-refresh-icon" class="fa-solid fa-arrows-rotate" title="Refresh access cache"></i></i></span>
</h1>

<p>
	Use this section to manage user access control. First, pick a site ...
</p>

<admin:siteSelector />

<div id="site-dependent" class="invis">
	<admin:ruleModeChooser />
	
	<admin:displayRules />
	
	<admin:ruleSelector />
	
	<admin:accessForm />
</div>

<div id="rule-delete-confirm" title="Delete selected rule">
  <p>
  	<span class="ui-icon ui-icon-alert" style="float:left; margin:12px 12px 20px 0;"></span>
  	The currently selected rule will be permanently deleted. There will be NO 'undo' option available. Are you sure?
  </p>
</div>