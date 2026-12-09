<%@ tag %><%@ include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>

<title>slepe web solutions | </title>
<meta http-equiv="content-type" content="text/html; charset=utf-8" />

<%-- 
	Key requirement for responsive layout on mobile phone. My phone has 2280 x 1080 pixels wide,
	and without this meta element, it would attempt to fit the desktop layout in both landscape and portrait mode.
	#responsive.
 --%>
<meta name="viewport" content="width=device-width, initial-scale=1.0" /> 
<meta name="description" content="" />
<meta name="keywords" content="" />

<!-- jQuery code -->
<link rel="stylesheet" href="//code.jquery.com/ui/1.11.0/themes/start/jquery-ui.css">
<script src="//ajax.googleapis.com/ajax/libs/jquery/1/jquery.min.js" type="text/javascript"></script>
<script src="//ajax.googleapis.com/ajax/libs/jqueryui/1/jquery-ui.min.js" type="text/javascript"></script>

<script src="https://kit.fontawesome.com/130710974e.js" crossorigin="anonymous"></script>

<admin:init />

<script src="${applicationContextPath}/resources/js/admin/main.js" type="text/javascript"></script>
<script src="${applicationContextPath}/resources/js/admin/user.js" type="text/javascript"></script>
<script src="${applicationContextPath}/resources/js/admin/access.js" type="text/javascript"></script>

<link rel="stylesheet" href="${applicationContextPath}/resources/css/main.css" type="text/css">
<link rel="stylesheet" href="${applicationContextPath}/resources/css/admin/user.css" type="text/css">
<link rel="stylesheet" href="${applicationContextPath}/resources/css/admin/access.css" type="text/css">

<cms:extraCSS />
<cms:extraJS />
