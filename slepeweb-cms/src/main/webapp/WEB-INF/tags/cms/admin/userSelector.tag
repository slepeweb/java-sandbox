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
		<span class="action-icon"><i id="user-update-icon" class="fa-solid fa-pencil"></i></i></span>
		<span class="action-icon"><i id="user-add-icon" class="fa-solid fa-plus"></i></span>
		<span class="action-icon"><i id="user-del-icon" class="fa-solid fa-trash-can"></i></span>
	</div>
</div>
