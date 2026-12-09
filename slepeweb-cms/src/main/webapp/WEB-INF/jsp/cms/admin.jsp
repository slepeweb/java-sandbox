<%@ 
	page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ 
	include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>

<admin:layout>
	<p class="emphasis">At your command, <span class="green">${_user.fullName} <i class="fa-solid fa-face-grin"></i></span></p>
	<p class="emphasis">
		This page allows the global admin to manage users and roles, as well as user access rights.
		To return to the content editor, <a href="${applicationContextPath}/page/editor">click here</a>.
	</p>
	
	<div id="flasher">
		<h2></h2>
	</div>
	
	<div id="admin-tabs">
		<ul>
			<li><a href="#user-tab">Users</a></li>
			<li><a href="#access-tab">Security</a></li>
			<li><a href="#page-tab">Pages</a></li>
		</ul>
		
		<div id="user-tab"><admin:userSection /></div>
		<div id="access-tab"><admin:accessSection /></div>
		<div id="page-tab"></div>
	</div>
</admin:layout>