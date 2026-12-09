<%@ tag %><%@ 
	include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>
        
<cms:debug><!-- tags/cms/admin/ruleSelector.tag --></cms:debug>

<div id="rule-selector-wrapper" class="gridded wide-row">
	<div class="inline-block">
		<label>Select rule:</label>
		<select id="rule-selector">
			<option value="0">Choose ...</option>
		</select>
	</div>
	
	<div class="inline-block">
		<span class="action-icon"><i id="rule-update-icon" class="fa-solid fa-pencil"></i></i></span>
		<span class="action-icon"><i id="rule-add-icon" class="fa-solid fa-plus"></i></span>
		<span class="action-icon"><i id="rule-del-icon" class="fa-solid fa-trash-can"></i></span>
	</div>
</div>
