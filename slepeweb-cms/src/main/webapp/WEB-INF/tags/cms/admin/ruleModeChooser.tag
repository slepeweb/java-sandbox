<%@ tag %><%@ 
	include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>
        
<cms:debug><!-- tags/cms/admin/ruleModeChooser.tag --></cms:debug>

<div id="rule-mode-chooser" class="gridded">
	<div>
		<input type="radio" name="mode-filter" value="r"> <span>Read rules</span>
		<input type="radio" name="mode-filter" value="w"> <span>Write rules</span>
	</div>
</div>
