<%@ 
	page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %><%@ 
	include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>

<admin:layout>
	<div id="flasher">
		<h2></h2>
	</div>
	
	<div id="non-admin">
		<p class="emphasis">At your command, <span class="green">${_user.fullName} <i class="fa-solid fa-face-grin"></i></span></p>
		<p class="emphasis">Update your user details below, or <a href="${applicationContextPath}/page/editor">click here</a> to return to the content editor.</p>
		<input type="hidden" name="nonAdminUserId" value="${_user.id}" />
		<admin:userForm personal="true" />
	</div>
</admin:layout>