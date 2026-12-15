_admin.user.dom = {}
_admin.user.tab = 'div#user-tab'


_admin.inputId = function(name) {
	return `input[name=${name}]`
}

_admin.user.dom.userSelectorWrapper = `${_admin.user.tab} div#user-selector-wrapper`
_admin.user.dom.siteSelectorWrapper = `${_admin.user.tab} div#site-selector-wrapper`
_admin.user.dom.rolesList = 'div#roles-list'
_admin.user.dom.rolesStr = `${_admin.user.dom.rolesList} textarea`

_admin.user.dom.userUpdateBlock = 'div#user-update-block'
_admin.user.dom.userSelector = 'select#user-selector'
_admin.user.dom.siteSelector = `${_admin.user.dom.siteSelectorWrapper} select#site-selector`
_admin.user.dom.userAddIcon = `${_admin.user.dom.userSelectorWrapper} i#user-add-icon`
_admin.user.dom.userUpdateIcon = `${_admin.user.dom.userSelectorWrapper} i#user-update-icon`
_admin.user.dom.userDeleteIcon = `${_admin.user.dom.userSelectorWrapper} i#user-del-icon`
_admin.user.dom.rolesUpdateIcon = `${_admin.user.dom.rolesList} i#roles-update-icon`
_admin.user.dom.userForm = 'div#user-form'
_admin.user.dom.adminOnlySection = 'div#admin-access-only'
_admin.user.dom.submitUserDetailsButton = `${_admin.user.dom.userForm} button.action`
_admin.user.dom.cancelForm = `${_admin.user.dom.userForm} button.reset`
_admin.user.dom.deleteConfirm = 'div#user-delete-confirm'
_admin.user.dom.nonAdminUserId = 'div#non-admin input[name=nonAdminUserId]'
_admin.user.dom.qandaWrapper = 'div#qanda-wrapper'

_admin.user.textInputValue = function(name, value) {
	let input$ = $(`${_admin.user.dom.userForm} ${_admin.inputId(name)}`);
	if (value !== undefined) {
		// setter
		input$.val(value)
	}
	
	// getter
	return input$.val()
}

_admin.user.checkboxInputValue = function(name, value) {
	let input$ = $(`${_admin.user.dom.userForm} ${_admin.inputId(name)}`);
	if (value !== undefined) {
		// setter (value must be a boolean value)
		input$.prop('checked', value)
	}

	// getter
	return input$.is(':checked') ? 'true' : 'false'
}

_admin.user.requestUserSectionData = function(andThen, arg) {
	
	_admin.clearFlash()

	let data = {
		userId: _admin.user.personalMode ? $(_admin.user.dom.nonAdminUserId).val() : $(_admin.user.dom.userSelector).val(),
		siteId: $(_admin.user.dom.siteSelector).val(),
	}

	let params = {data: data, dataType: 'json', mimeType: 'application/json'}
	_admin.ajax('get', '/admin/user/form', params, function(resp) {
		
		if (! resp.error) {
			let targetUser = resp.data[0]
			let allUsers = resp.data[1]
			let roles4Site = resp.data[2]
			let qandAList = resp.data[3]
			let isAdminRequest = resp.data[4]
			
			_admin.user.populateUserSelector(data.userId, allUsers)			
			_admin.user.populateUserDetails(targetUser, isAdminRequest)
			_admin.user.populateRoles(roles4Site, data.userId && data.siteId)
			_admin.user.populateQandA(qandAList)
			
			if (andThen) {
				andThen(arg)
			}
		}
	})
}

_admin.user.clearUserDetails = function() {
	_admin.user.populateUserDetails({
		id: 0,
		alias: '',
		firstName: '',
		lastName: '',
		email: '',
		phone: '',
		password: '',
		enabled: false,
		editor: false,
	})
}

_admin.user.populateUserSelector = function(userId, allUsers) {
	if (! _admin.user.personalMode) {
		let select$ = $(_admin.user.dom.userSelector).empty()
		select$.append('<option value="0">Choose ...</option>')
		let selected = false
		
		for (u of allUsers) {
			selected = userId == u.id
			select$.append(`<option value="${u.id}" ${selected ? 'selected' : ''}>${u.fullNameReversed}</option>`)
		}
	}
}

_admin.user.populateSiteSelector = function(siteId, allSites) {
	let select$ = $(_admin.user.dom.siteSelector).empty()
	select$.append('<option value="0">Choose ...</option>')
	let selected = false
	
	for (s of allSites) {
		selected = siteId == s.id
		select$.append(`<option value="${s.id}" ${selected ? 'selected' : ''}>${s.name}</option>`)
	}
}

_admin.user.populateRoles = function(allRoles, andEnable = false) {
	let text$ = $(_admin.user.dom.rolesStr)
	let value = allRoles.join('\n')
	text$.val(value)
	
	! andEnable ? text$.prop('disabled', true) : text$.removeProp('disabled')
}

_admin.user.populateUserDetails = function(user, isAdminRequest = false) {
	_admin.user.textInputValue('id', user.id)
	_admin.user.textInputValue('alias', user.alias)
	_admin.user.textInputValue('firstname', user.firstName)
	_admin.user.textInputValue('lastname', user.lastName)
	_admin.user.textInputValue('email', user.email)
	_admin.user.textInputValue('phone', user.phone)
	_admin.user.textInputValue('password', '')
	_admin.user.checkboxInputValue('enabled', user.enabled)
	_admin.user.checkboxInputValue('editor', user.editor)
	
	if (_admin.user.textInputValue('personal') === 'true') {
		$(_admin.user.dom.userForm).removeClass('invis')
	}
	
	if (isAdminRequest) {
		$('input.admin-only').removeProp('disabled')
	}
	
	$(`${_admin.user.dom.userForm} h2`).text(user.id === 0 ? 'Create new user' : `Update user '${user.fullNameReversed}'`)

}

_admin.user.populateQandA = function(list) {
	// Clear all qanda fields, since 'list' won't always be fully populated
	$(`${_admin.user.dom.qandaWrapper} input`).val('')
	
	for (let i = 0; i < list.length; i++) {
		_admin.user.textInputValue('q' + i, list[i].question)
		_admin.user.textInputValue('a' + i, list[i].answer)
	}
}

_admin.user.displayUserDetails = function(flag) {
	_admin.makeVisible(_admin.user.dom.userForm, flag)
}

_admin.user.fadeSection = function(sections, nofade = false) {
	let lo = 'lolight'
	let ele$
	
	for (let i = 0; i < sections.length; i++) {
		if (sections[i] === 1) {
			ele$ = $(_admin.user.dom.userSelectorWrapper)
			! nofade ? ele$.addClass(lo) : ele$.removeClass(lo)
		}
		
		if (sections[i] === 2) {
			ele$ = $(_admin.user.dom.siteSelectorWrapper)
			! nofade ? ele$.addClass(lo) : ele$.removeClass(lo)
		}
		
		if (sections[i] === 3) {
			ele$ = $(_admin.user.dom.rolesList)
			! nofade ? ele$.addClass(lo) : ele$.removeClass(lo)
		}
	}
}

_admin.user.deleteUser = function() {
	let data = {
		userId: $(_admin.user.dom.userSelector).val(),
	}

	if (data.userId === '0') {
		_admin.flash({error: true, message: 'Please identify the user for deletion'})
		return
	}

	let params = {data: data, dataType: 'json', mimeType: 'application/json'}

	_admin.ajax('post', '/admin/user/delete', params, function(resp) {		
		_admin.makeVisible(_admin.user.dom.userForm, false)
		_admin.user.requestUserSectionData(_admin.flash, resp)
	})
}

_admin.user.submitQandA = function(data) {
	let name
	for (let i = 0; i < 3; i++) {
		name = 'q' + i
		data[name] = _admin.user.textInputValue(name) 
		name = 'a' + i
		data[name] = _admin.user.textInputValue(name) 
	}
}



$(function(){
	_admin.user.personalMode = $(_admin.user.dom.nonAdminUserId).length > 0
	
	_admin.user.dialog.deleteUser = $(_admin.user.dom.deleteConfirm).dialog({
		autoOpen: false,
		resizable: false,
		height: "auto",
		width: 400,
		modal: true,
		buttons: {
			'Delete user': function() {
				_admin.user.deleteUser()
				$(this).dialog('close');
			},
			Cancel: function() {
				$(this).dialog('close');
			}
		},
	});
		
	_admin.user.requestUserSectionData()
	
	$(_admin.user.dom.userSelector).change(function() {
		_admin.unhide(_admin.user.dom.userUpdateBlock, $(this).val() > 0)
		_admin.user.requestUserSectionData()
	})
	
	$(_admin.user.dom.siteSelector).change(function() {
		_admin.user.requestUserSectionData()
	})

	$(_admin.user.dom.userAddIcon).click(function() {
		_admin.unhide(_admin.user.dom.userUpdateBlock, false)
		$(_admin.user.dom.userSelector).val(0)
		_admin.user.clearUserDetails()
		_admin.user.displayUserDetails(true)
		_admin.user.fadeSection([1,2,3]);
	})

	$(_admin.user.dom.userUpdateIcon).click(function() {
		_admin.user.requestUserSectionData()
		_admin.user.displayUserDetails(true)
		_admin.user.fadeSection([1,2,3]);
	})
	
	$(_admin.user.dom.submitUserDetailsButton).click(function() {
		
		let data = {
			userId: _admin.user.personalMode ? $(_admin.user.dom.nonAdminUserId).val() : $(_admin.user.dom.userSelector).val(),
			alias: _admin.user.textInputValue('alias'),
			firstname: _admin.user.textInputValue('firstname'),
			lastname: _admin.user.textInputValue('lastname'),
			email: _admin.user.textInputValue('email'),
			phone: _admin.user.textInputValue('phone'),
			password: _admin.user.textInputValue('password'),
			editor: _admin.user.checkboxInputValue('editor'),
			enabled: _admin.user.checkboxInputValue('enabled'),
		}
		
		_admin.user.submitQandA(data)
		
		if (
			data.alias.trim().length === 0 ||
			data.firstname.trim().length === 0 ||
			data.lastname.trim().length === 0 ||
			data.email.trim().length === 0) {
				
				_admin.flash({error: true, message: 'Please complete mandatory fields'})
				return				
		}
		
		let params = {data: data, dataType: 'json', mimeType: 'application/json'}
		
		_admin.ajax('post', '/admin/user/save', params, function(resp) {
			_admin.user.requestUserSectionData(_admin.flash, resp)
			_admin.user.displayUserDetails(_admin.user.personalMode)
		})
		
		_admin.user.fadeSection([1,2,3], true)
	})
	
	
	$(_admin.user.dom.userDeleteIcon).click(function() {		
		_admin.user.dialog.deleteUser.dialog('open')		
	})
	
		
	$(_admin.user.dom.cancelForm).click(function() {
		_admin.user.displayUserDetails(false)
		_admin.user.fadeSection([1,2,3], true)
	})

	$(_admin.user.dom.rolesUpdateIcon).click(function() {
		let data = {
			userId: $(_admin.user.dom.userSelector).val(),
			siteId: $(_admin.user.dom.siteSelector).val(),
			rolesStr: $(_admin.user.dom.rolesStr).val(),
		}
		
		if ( data.userId === '0' || data.siteId === '0') {
			_admin.flash({error: true, message: 'Please select a user and a site'})
			return;
		}
		
		let params = {data: data, dataType: 'json', mimeType: 'application/json'}
		
		_admin.ajax('post', '/admin/user/roles/save', params, function(resp) {
			_admin.flash(resp)
			_admin.user.displayUserDetails(false)
		})
		
		_admin.user.fadeSection([1,2,3], true)
	})

})