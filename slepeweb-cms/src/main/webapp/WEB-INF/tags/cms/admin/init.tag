<%@ tag %><%@ include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>
        
<cms:debug><!-- tags/cms/admin/init.tag --></cms:debug>

<script type="text/javascript">
	/*
		What happens in this file happens once per page load. Subsequent refreshes of the item
		editor do not execute these instructions again.
	*/
	
	var _admin = {
		dom: {
			flasher: 'div#flasher h2',
		},
		fmt: {},
		user: {
			dialog: {},
		},
		access: {
			fmt: {},
			dialog: {},
		},
		
		ctx: '${applicationContextPath}',
		rootItemOrigId: '${rootItem.origId}',
	};
		
	$(function() {
		_admin.populateSiteSelectors()	
		
		$('div#admin-tabs').tabs()
	})

</script>

