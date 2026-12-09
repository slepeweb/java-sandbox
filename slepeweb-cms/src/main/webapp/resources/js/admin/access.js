_admin.access.dom = {}

_admin.access.tab = 'div#access-tab'
_admin.access.dom.accessForm = 'div#access-form'

_admin.access.dom.siteSelectorWrapper = `${_admin.access.tab} div#site-selector-wrapper`
_admin.access.dom.siteSelector = `${_admin.access.dom.siteSelectorWrapper} select#site-selector`
_admin.access.dom.modeRadio = `${_admin.access.tab} input[name=mode]`
_admin.access.dom.modeFilterRadio = `${_admin.access.tab} input[name=mode-filter]`
_admin.access.dom.ruleSelectorWrapper = `${_admin.access.tab} div#rule-selector-wrapper`
_admin.access.dom.ruleSelector = `${_admin.access.tab} select#rule-selector`
_admin.access.dom.ruleAddIcon = `${_admin.access.dom.ruleSelectorWrapper} i#rule-add-icon`
_admin.access.dom.ruleUpdateIcon = `${_admin.access.dom.ruleSelectorWrapper} i#rule-update-icon`
_admin.access.dom.ruleDeleteIcon = `${_admin.access.dom.ruleSelectorWrapper} i#rule-del-icon`
_admin.access.dom.submitRuleFormButton = `${_admin.access.dom.accessForm} button.action`
_admin.access.dom.cancelForm = `${_admin.access.dom.accessForm} button.reset`
_admin.access.dom.deleteConfirm = 'div#rule-delete-confirm'
_admin.access.dom.rulesTable = 'table#rules-table'

_admin.access.fmt.status = function(i) {
	if (i === -1) {
		return 'Denied'
	}
	else if (i === 0) {
		return 'Provisional grant'
	}
	
	return 'Granted'
}

_admin.access.fmt.mode = function(str) {
	if (str === 'r') {
		return 'Visitor'
	}
	
	return 'Editor'
}

_admin.access.textInputValue = function(name, value) {
	let input$ = $(`${_admin.access.dom.accessForm} ${_admin.inputId(name)}`);
	if (value !== undefined) {
		// setter
		input$.val(value)
	}
	
	// getter
	return input$.val()
}

_admin.access.checkboxInputValue = function(name, value) {
	let input$ = $(`${_admin.access.dom.accessForm} ${_admin.inputId(name)}`);
	if (value !== undefined) {
		// setter (value must be a boolean value)
		input$.prop('checked', value)
	}

	// getter
	return input$.is(':checked') ? 'true' : 'false'
}

_admin.access.requestRules = function(andThen, arg) {
	
	_admin.clearFlash()
	
	let siteId = $(_admin.access.dom.siteSelector).val()
	if (siteId === "0") {
		_admin.flash({error:true, message: 'Please first select your site'})
		return
	}

	let data = {
		siteId: siteId,
		mode: $(`${_admin.access.dom.modeFilterRadio}:checked`).val(),
	}

	let params = {data: data, dataType: 'json', mimeType: 'application/json'}
	_admin.ajax('post', '/admin/access/rules/get', params, function(resp) {
		
		let select$ = $(_admin.access.dom.ruleSelector).empty()
		_admin.appendOption(select$, 0, 'Choose ...')
		
		if (! resp.error) {
			let rules = resp.data
			for (let i = 0; i < rules.length; i++) {
				_admin.appendOption(select$, rules[i].id, rules[i].name)
			}
			
			_admin.access.populateRulesTable(rules)
			
			if (andThen) {
				andThen(arg)
			}
		}
	})
}

_admin.access.populateRulesTable = function(rules) {
	let table$ = $(_admin.access.dom.rulesTable).empty()
	let str = ''
	
	let headings = 	['Enabled', 'Name', 'Tag', 'Item type', 'Template', 'Item path', 'Owner', 
		'Role', 'Access']
			
	let fields = [
		['enabled', 'checkbox', _admin.fmt.yesno], 
		['name', 'text'], 
		['tagPattern', 'text', _admin.fmt.notNull],
		['typePattern', 'text', _admin.fmt.notNull], 
		['templatePattern', 'text', _admin.fmt.notNull], 
		['itemPathPattern', 'text', _admin.fmt.notNull], 
		['ownerIdPattern', 'text', _admin.fmt.notNull], 
		['rolePattern', 'text', _admin.fmt.notNull], 
		['access', 'radio', _admin.access.fmt.status]]

	let row = '<tr>'
	for (let i = 0; i < headings.length; i++) {
		row += `<th>${headings[i]}</th>`
	}
	row += '</tr>'
	str += row	
	
	for (let i = 0; i < rules.length; i++) {
		row = `<tr data-id="${rules[i].id}">`
		
		let field, value, displayValue
		for (let j = 0; j < fields.length; j++) {
			field = fields[j]
			value = rules[i][field[0]]
			displayValue = value;

			for (let k = 2; k < field.length; k++) {
				displayValue = field[k](value)
			}
			row += `<td data-name="${field[0]}" data-type="${field[1]}" data-value="${value}">${displayValue}</td>`
		}
		row += '</tr>'
		str += row
	}
	
	table$.append(str)
}

_admin.access.populateRuleForm = function() {
	let ruleId = $(_admin.access.dom.ruleSelector).val()
	_admin.reveal($(_admin.access.dom.accessForm), true)
	
	// mode is handled separately
	let mode = $(`${_admin.access.dom.modeFilterRadio}:checked`).val()
	$(`${_admin.access.dom.accessForm} input[name=mode]`).each(function() {
		let option$ = $(this)
		if (option$.attr('value') == mode) {
			option$.prop('checked', true)
		}
	})
	
	$(`${_admin.access.dom.rulesTable} tr[data-id=${ruleId}]`).children().each(function() {
		let td$ = $(this)
		let name = td$.attr('data-name')
		let value = td$.attr('data-value')
		let inputType = td$.attr('data-type')
		let displayValue = td$.text()
		let input$ = $(`${_admin.access.dom.accessForm} input[name=${name}]`)
		
		if (inputType === 'text') {
			input$.val(displayValue)
		}
		else if (inputType === 'radio') {
			input$.each(function() {
				let option$ = $(this)
				if (option$.attr('value') == value) {
					option$.prop('checked', true)
				}
			})
		}
		else if (inputType === 'checkbox') {
			input$.prop('checked', true)
		}
	})
}

_admin.access.hideRulesTable = function(flag) {
	let form$ = $(_admin.access.dom.ruleForm)
	if (flag) {
		form$.addClass('invis')
	}
	else {
		form$.removeClass('invis')
	}
}

_admin.access.deleteRule = function() {
}



$(function(){
	// Default mode filter to 'r'
	$(`${_admin.access.dom.modeFilterRadio}:first-child`).prop('checked', true)
	
	_admin.access.dialog.deleteRule = $(_admin.access.dom.deleteConfirm).dialog({
		autoOpen: false,
		resizable: false,
		height: "auto",
		width: 400,
		modal: true,
		buttons: {
			'Delete user': function() {
				_admin.access.deleteRule()
				$(this).dialog('close');
			},
			Cancel: function() {
				$(this).dialog('close');
			}
		},
	});
	
	$(_admin.access.dom.siteSelector).change(function() {
		_admin.access.requestRules()
	})
		
	$(_admin.access.dom.modeFilterRadio).click(function() {
		let form$ = $(_admin.access.dom.accessForm)
		if (! form$.hasClass('invis')) {
			form$.addClass('invis')
		}

		_admin.access.requestRules()
	})

	$(_admin.access.dom.ruleSelector).change(function() {
		if (! $(_admin.access.dom.accessForm).hasClass('invis')) {
			_admin.access.populateRuleForm()
		}
	})
	
	$(_admin.access.dom.ruleAddIcon).click(function() {
		/*
		_admin.access.clearUserDetails()
		_admin.access.hideRulesTable(true)
		_admin.access.fadeSection([1,2,3]);
		*/
	})

	$(_admin.access.dom.ruleUpdateIcon).click(function() {
		_admin.access.populateRuleForm()
	})
	
	$(_admin.access.dom.submitRuleFormButton).click(function() {
		/*
		let data = {
			userId: _admin.access.personalMode ? $(_admin.access.dom.nonAdminUserId).val() : $(_admin.access.dom.userSelector).val(),
			alias: _admin.access.textInputValue('alias'),
			firstname: _admin.access.textInputValue('firstname'),
			lastname: _admin.access.textInputValue('lastname'),
			email: _admin.access.textInputValue('email'),
			phone: _admin.access.textInputValue('phone'),
			password: _admin.access.textInputValue('password'),
			editor: _admin.access.checkboxInputValue('editor'),
			enabled: _admin.access.checkboxInputValue('enabled'),
		}
		
		_admin.access.submitQandA(data)
		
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
			_admin.access.requestRules(_admin.flash, resp)
			_admin.access.hideRulesTable(_admin.access.personalMode)
		})
		
		_admin.access.fadeSection([1,2,3], true)
		*/
	})
	
	
	$(_admin.access.dom.ruleDeleteIcon).click(function() {		
		_admin.access.dialog.deleteRule.dialog('open')		
	})
	
		
	$(_admin.access.dom.cancelForm).click(function() {
		_admin.reveal($(_admin.access.dom.ruleForm), false)
	})


})