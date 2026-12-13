<%@ tag %><%@ include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>
        
<cms:debug><!-- tags/cms/admin/userSection.tag --></cms:debug>

<h1>User admin</h1>

<p>
	Use this section to manage users. First, pick a user from the menu, or click to add a new user. For existing users,
	you can update the user details, or delete the user.
</p>

<p>
	If you then select a site, you will then be able to update the currently selected user's roles on that site.
</p>

<admin:userSelector />
<admin:userForm />
<admin:siteSelector />

<div id="roles-list" class="gridded">
	<div>
		<h3>Roles for site:</h3>
		<textarea disabled name="roles" rows="4" autocomplete="off"></textarea>
	</div>

	<div class="inline-block">
		<span class="action-icon"><i id="roles-update-icon" class="fa-solid fa-share"></i></i></span>
	</div>
</div>

<div id="user-delete-confirm" title="Delete selected user?">
  <p>
  	<span class="ui-icon ui-icon-alert" style="float:left; margin:12px 12px 20px 0;"></span>
  	The currently selected user will be permanently deleted. There will be NO 'undo' option available. Are you sure?
  </p>
</div>