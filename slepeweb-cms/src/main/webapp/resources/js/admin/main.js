_admin.ajax = function(method, url, data, success, fail) {
	let params = {
		type: method,
		cache: false,
		xhr: data.xhr,
		data: data.data,
		contentType: data.contentType,
		dataType: data.dataType,
		mimeType: data.mimeType,
		success: success,
		processData: data.processData,
		error: fail
	}
	
	if (! params.error) {
		params.error = function(a, b, c) {
			console.log("Server error:", '\na:', a, '\nb:', b, '\nc:', c);
		}
	}
	
	$.ajax(_admin.ctx + url, params);
}

_admin.flash = function(resp) {
	let h$ = $(_admin.dom.flasher)
	h$.text(resp.message)
	resp.error ? h$.addClass('error') : h$.removeClass('error')
}

_admin.clearFlash = function() {
	$(_admin.dom.flasher).text('')
}

_admin.makeVisible = function(ele, flag = true) {
	_admin.display(ele, 'invis', flag)
}

_admin.unhide = function(ele, flag = true) {
	_admin.display(ele, 'hidden', flag)
}

_admin.display = function(ele, clazz = 'invis', flag = true) {
	if (flag) {
		$(ele).removeClass(clazz)
	}
	else {
		$(ele).addClass(clazz)
	}
}

_admin.inputId = function(name) {
	return `input[name=${name}]`
}

_admin.populateSiteSelectors = function() {
	
	let params = {dataType: 'json', mimeType: 'application/json'}
	_admin.ajax('get', '/admin/sites', params, function(resp) {
		
		let select$ = $(`${_admin.user.dom.siteSelector}, ${_admin.access.dom.siteSelector}`)
		for (s of resp.data) {
			select$.append(`<option value="${s.id}">${s.name}</option>`)
		}
	})
}

_admin.appendOption = function(selector$, value, label) {
	selector$.append(`<option value="${value}">${label}</option>`)
}

_admin.fmt.yesno = function(arg, reverse = false) {
	if (! reverse) {
		return arg ? 'yes' : 'no'
	}
	
	return arg === 'true' || b === 'yes'
}

_admin.fmt.notNull = function(arg) {
	return arg === null ? '' : arg
}
