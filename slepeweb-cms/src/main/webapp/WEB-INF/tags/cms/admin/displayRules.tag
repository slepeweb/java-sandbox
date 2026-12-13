<%@ tag %><%@ include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>
        
<cms:debug><!-- tags/cms/admin/displayRules.tag --></cms:debug>

<div class="invis">
	<table id="rules-data-table">
	</table>
</div>

<p>Rule order is important - use the up/down buttons to move the selected rule. Each rule is tested in order against an item
to determine whether the user has access to that item. Each test results in one of 3 possibilities, namely
a) Denied, b) Provisionally granted (but consider also subsequent rules), or c) Granted (full stop).</p>

<div class="wide-row">
	<table id="rules-display-table">
	</table>
</div>

