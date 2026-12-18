<%@ tag %><%@ 
	include file="/WEB-INF/jsp/tagDirectives.jsp" %><%@ 
	attribute name="entity" required="true" rtexprvalue="true" %><%@ 
	attribute name="many" required="false" rtexprvalue="true" %><%@ 
	attribute name="menuadd" required="false" rtexprvalue="true" type="java.util.List" %>

<!-- standardFormPageHeading.tag -->

<mny:standardFormLabels entity="${entity}" />

<mny:pageHeading heading="${_pageHeading}">
	<mny:standardFormMenu entity="${entity}" many="${many} " menuadd="${menuadd}" />
</mny:pageHeading>
	