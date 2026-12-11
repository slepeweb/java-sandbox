<%@ tag %><%@ 
	include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>
        
<cms:debug><!-- tags/cms/admin/userSelector.tag --></cms:debug>

<div id="user-selector-wrapper" class="gridded wide-row">
	<div class="inline-block">
		<label>Select user:</label>
		<select id="user-selector">
			<option value="0">Choose ...</option>
		</select>
	</div>
	
	<div class="inline-block">
		<span class="action-icon"><i id="user-add-icon" class="fa-solid fa-plus" title="Add new user"></i></span>
		
		<div id="user-update-block" class="inline-block hidden">
			<span class="action-icon"><i id="user-update-icon" class="fa-solid fa-pencil" title="Update selected user"></i></i></span>
			<span class="action-icon"><i id="user-del-icon" class="fa-solid fa-trash-can" title="Delete selected user"></i></span>
		</div>
	</div>
</div>
