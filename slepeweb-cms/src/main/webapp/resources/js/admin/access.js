_admin.access.dom = {}

_admin.access.tab = 'div#access-tab'
_admin.access.dom.siteDependent = 'div#site-dependent'
_admin.access.dom.accessForm = 'div#access-form'
_admin.access.dom.emptyAccessForm = 'div#empty-access-form'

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
_admin.access.dom.ruleUpdateBlock = 'div#rule-update-block'
_admin.access.dom.rulesDisplayTable = 'table#rules-display-table'
_admin.access.dom.rulesDataTable = 'table#rules-data-table'
_admin.access.dom.moveRuleUpIcon = 'i#rule-moveup-icon'
_admin.access.dom.moveRuleDownIcon = 'i#rule-movedown-icon'
_admin.access.dom.commitRuleOrderingIcon = 'i#rule-movesave-icon'
_admin.access.dom.cacheRefreshIcon = 'i#cache-refresh-icon'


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
	let input$ = $(`${_admin.access.dom.accessForm} ${_admin.inputId(name)}:checked`);
	if (value !== undefined) {
		// setter (value must be a boolean value)
		input$.prop('checked', value)
	}

	// getter
	return input$.val()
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
	_admin.ajax('post', '/admin/access/rule/get', params, function(resp) {
		
		let select$ = $(_admin.access.dom.ruleSelector).empty()
		_admin.appendOption(select$, 0, 'Choose ...')
		
		if (! resp.error) {
			let rules = resp.data
			for (let i = 0; i < rules.length - 1; i++) {
				_admin.appendOption(select$, rules[i].id, rules[i].name)
			}
			
			_admin.access.populateRulesTable(rules, siteId)
			
			if (andThen) {
				andThen(arg)
			}
		}
	})
}

_admin.access.populateRulesTable = function(rules, selectedId = 0) {
	
	let fields = [
		['enabled', 'checkbox', _admin.fmt.yesno], 
		['name', 'text', _admin.fmt.notNull], 
		['tagPattern', 'text', _admin.fmt.notNull],
		['typePattern', 'text', _admin.fmt.notNull], 
		['templatePattern', 'text', _admin.fmt.notNull], 
		['itemPathPattern', 'text', _admin.fmt.notNull], 
		['ownerIdPattern', 'text', _admin.fmt.notNull], 
		['rolePattern', 'text', _admin.fmt.notNull], 
		['access', 'radio', _admin.access.fmt.status]]

	let dataTable = '', displayTable = ''
	
	for (let i = 0; i < rules.length; i++) {
		let dataCells = '', summary = ''
		
		let field, value, displayValue
		let enabled = false
		
		for (let j = 0; j < fields.length; j++) {
			field = fields[j]
			value = rules[i][field[0]]
			displayValue = value;

			for (let k = 2; k < field.length; k++) {
				displayValue = field[k](value)
			}
			dataCells += `<td data-name="${field[0]}" data-type="${field[1]}" data-value="${value}">${displayValue}</td>`
			
			if (field[0] === 'enabled' && displayValue === 'yes') {enabled = true}
			
			if (field[0] !== 'name' && field[0] !== 'enabled' && displayValue) {
				if (summary) {summary += ', '}
				summary += `<span class="strong">${field[0]}</span>: ${displayValue}`
			}
		}

		if (! enabled) {
			summary += `<span class="strong"> (*Disabled*)</span>`
		}
		
		let dataRow = `<tr data-id="${rules[i].id}">${dataCells}</tr>`
		let displayRow = `<tr data-id="${rules[i].id}"><td><strong>${rules[i].name}</strong></td><td>${summary}</td></tr>`
		dataTable += dataRow
		displayTable += displayRow
	}
	
	$(_admin.access.dom.rulesDisplayTable).empty().append(displayTable)
	$(_admin.access.dom.rulesDataTable).empty().append(dataTable)
}

_admin.access.populateRuleForm = function() {
	let ruleId = $(_admin.access.dom.ruleSelector).val()
	let ruleName = $(`${_admin.access.dom.ruleSelector} option:selected`).text()
	_admin.makeVisible(_admin.access.dom.accessForm)
	
	$(`${_admin.access.dom.accessForm} h2`).text(ruleId === '0' ? 'Create new rule' : `Update rule '${ruleName}'`)
	
	// mode is handled separately
	let mode = $(`${_admin.access.dom.modeFilterRadio}:checked`).val()
	$(`${_admin.access.dom.accessForm} input[name=mode]`).each(function() {
		let option$ = $(this)
		if (option$.attr('value') == mode) {
			option$.prop('checked', true)
		}
	})
	
	$(`${_admin.access.dom.rulesDataTable} tr[data-id=${ruleId}]`).children().each(function() {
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

_admin.access.saveRule = function() {
	let data = {
		siteId: $(_admin.access.dom.siteSelector).val(),
		ruleId: $(_admin.access.dom.ruleSelector).val(),
		mode: _admin.access.checkboxInputValue('mode'),
		enabled: _admin.access.checkboxInputValue('enabled'),
		name: _admin.access.textInputValue('name'),
		tagPattern: _admin.access.textInputValue('tagPattern'),
		typePattern: _admin.access.textInputValue('typePattern'),
		templatePattern: _admin.access.textInputValue('templatePattern'),
		itemPathPattern: _admin.access.textInputValue('itemPathPattern'),
		ownerIdPattern: _admin.access.textInputValue('ownerIdPattern'),
		rolePattern: _admin.access.textInputValue('rolePattern'),
		access: _admin.access.checkboxInputValue('access'),
	}

	if (data.name.trim().length === 0 ) {
		_admin.flash({error: true, message: 'Please complete mandatory fields'})
		return				
	}

	let params = {data: data, dataType: 'json', mimeType: 'application/json'}

	_admin.ajax('post', '/admin/access/rule/save', params, function(resp) {
		_admin.access.requestRules(_admin.flash, resp)
		_admin.makeVisible(_admin.access.dom.accessForm, false)
	})

}

_admin.access.deleteRule = function() {
	let data = {
		ruleId: $(_admin.access.dom.ruleSelector).val(),
	}

	if (data.ruleId === '0') {
		_admin.flash({error: true, message: 'Please identify the rule for deletion'})
		return
	}

	let params = {data: data, dataType: 'json', mimeType: 'application/json'}

	_admin.ajax('post', '/admin/access/rule/delete', params, function(resp) {		
		_admin.makeVisible(_admin.access.dom.accessForm, false)
		_admin.access.requestRules(_admin.flash, resp)
	})
}

_admin.access.reorderRule = function(step) {
	_admin.clearFlash()
	
	let ruleId = $(_admin.access.dom.ruleSelector).val()
	if (ruleId === "0") {
		_admin.flash({error: true, message: 'Please first select a rule'})
		return
	}
	
	let trList$ = $(`${_admin.access.dom.rulesDisplayTable} tr`)
	for (let i = 0; i < trList$.length; i++) {
		let tr$ = $(trList$[i])
		if (tr$.attr('data-id') === ruleId) {
			if (step > 0) {
				// Move row upwards
				let prev$ = tr$.prev('tr')
				if (prev$.length > 0) {
					tr$.insertBefore(prev$)
				}
			}
			else {
				// Move row downwards
				let next$ = tr$.next('tr')
				if (next$.length > 0 && next$.attr('data-id') !== '0') {
					tr$.insertAfter(next$)
				}
			}
		}
	}
}

_admin.access.commitRuleReorder = function() {
	let ruleIds = []
	$(`${_admin.access.dom.rulesDisplayTable} tr`).each(function() {
		let ruleId = $(this).attr('data-id')
		if (ruleId > 0) {
			ruleIds.push(ruleId)
		}
	})

	let data = {
		ruleIds: ruleIds.join(),
	}
	
	let params = {data: data, dataType: 'json', mimeType: 'application/json'}
	
	_admin.ajax('post', '/admin/access/rule/reorder', params, function(resp) {		
		_admin.makeVisible(_admin.access.dom.accessForm, false)
		_admin.access.requestRules(_admin.flash, resp)
	})
}

_admin.access.ruleIsSelected = function() {
	let flag =  $(_admin.access.dom.ruleSelector).val() > 0
	if (! flag) {
		_admin.flash({error: true, message: "Select a rule before attempting to modify/delete it"})
	}
	return flag
}

_admin.access.refreshCache = function() {
	let params = {dataType: 'json', mimeType: 'application/json'}

	_admin.ajax('get', '/admin/$cache_refresh$', params, function(resp) {		
		_admin.unhide(_admin.access.dom.cacheRefreshIcon, false)
		_admin.flash(resp)
	})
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
			'Delete rule': function() {
				_admin.access.deleteRule()
				$(this).dialog('close');
			},
			Cancel: function() {
				$(this).dialog('close');
			}
		},
	});
	
	$(_admin.access.dom.siteSelector).change(function() {
		let div$ = $(_admin.access.dom.siteDependent)		
		$(this).val() === '0' ? div$.addClass('invis') : div$.removeClass('invis')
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
		_admin.clearFlash()

		if (! $(_admin.access.dom.accessForm).hasClass('invis')) {
			_admin.access.populateRuleForm()
		}
		
		let ruleId = $(this).val()
		_admin.unhide(_admin.access.dom.ruleUpdateBlock, ruleId > 0)
		
		$(`${_admin.access.dom.rulesDisplayTable} tr`).removeClass('highlight')
		$(`${_admin.access.dom.rulesDisplayTable} tr[data-id=${ruleId}]`).addClass('highlight')
	})
	
	$(_admin.access.dom.ruleAddIcon).click(function() {
		$(_admin.access.dom.ruleSelector).val(0)
		_admin.unhide(_admin.access.dom.ruleUpdateBlock, false)
		_admin.access.populateRuleForm()
	})

	$(_admin.access.dom.ruleUpdateIcon).click(function() {
		_admin.access.populateRuleForm()
	})
	
	$(_admin.access.dom.submitRuleFormButton).click(function() {
		_admin.access.saveRule()
	})
	
	
	$(_admin.access.dom.ruleDeleteIcon).click(function() {		
		_admin.access.dialog.deleteRule.dialog('open')
	})
	
		
	$(_admin.access.dom.cancelForm).click(function() {
		_admin.makeVisible(_admin.access.dom.accessForm, false)
	})

	$(_admin.access.dom.moveRuleUpIcon).click(function() {
		_admin.access.reorderRule(1)
	})

	$(_admin.access.dom.moveRuleDownIcon).click(function() {
		_admin.access.reorderRule(-1)
	})

	$(_admin.access.dom.commitRuleOrderingIcon).click(function() {
		_admin.access.commitRuleReorder()
	})

	$(_admin.access.dom.cacheRefreshIcon).click(function() {
		_admin.access.refreshCache()
	})

})