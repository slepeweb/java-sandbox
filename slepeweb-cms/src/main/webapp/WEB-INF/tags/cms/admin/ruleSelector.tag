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
		<span class="action-icon"><i id="rule-add-icon" class="fa-solid fa-plus" title="Add new rule"></i></span>
		
		<div id="rule-update-block" class="inline-block hidden">
			<span class="action-icon"><i id="rule-moveup-icon" class="fa-solid fa-angles-up" title="Move selected rule up"></i></i></span>
			<span class="action-icon"><i id="rule-movedown-icon" class="fa-solid fa-angles-down" title="Move selected rule down"></i></i></span>
			<span class="action-icon"><i id="rule-movesave-icon" class="fa-regular fa-floppy-disk" title="Save rule ordering"></i></i></span>
			<span class="action-icon"><i id="rule-update-icon" class="fa-solid fa-pencil" title="Edit selected rule"></i></i></span>
			<span class="action-icon"><i id="rule-del-icon" class="fa-solid fa-trash-can" title="Deleted selected rule"></i></span>
		</div>
	</div>
</div>
