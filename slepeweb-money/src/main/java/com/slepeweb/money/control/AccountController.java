package com.slepeweb.money.control;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.view.RedirectView;

import com.slepeweb.money.Util;
import com.slepeweb.money.bean.Account;
import com.slepeweb.money.bean.SavingsAccount;
import com.slepeweb.money.bean.User;
import com.slepeweb.money.service.AccountService;
import com.slepeweb.money.service.TransactionService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/account")
public class AccountController extends BaseController {
	
	private static Logger LOG = Logger.getLogger(AccountController.class);

	@Autowired private AccountService accountService;
	@Autowired private TransactionService transactionService;
	
	@RequestMapping(value="/list")	
	public String listAll(ModelMap model) { 
		List<Account> open = this.accountService.getAll(false);
		List<Account> all = this.accountService.getAll(true);
		
		// Remove all open accounts from the 'all' collection
		Iterator<Account> iter = all.iterator();
		Account a;
		while (iter.hasNext()) {
			a = iter.next();
			if (! a.isClosed()) {
				iter.remove();
			}
		}
		
		model.addAttribute("_openAccounts", open);
		model.addAttribute("_closedAccounts", all);
		return "accountList";
	}
		
	@RequestMapping(value="/list/savings")	
	public String listSavings(ModelMap model) { 
		List<Account> open = this.accountService.getAllSavings();
		model.addAttribute("_savings", open);
		return "savingsList";
	}
		
	@RequestMapping(value="/add", method=RequestMethod.GET)
	public String addForm(ModelMap model) {
		
		model.addAttribute("_account", new Account());
		
		// Cater for possibility that account type will be 'savings'
		model.addAttribute("_savings", new SavingsAccount());
		model.addAttribute("_formMode", "add");
		return "accountForm";
	}
	
	@RequestMapping(value="/form/{accountId}", method=RequestMethod.GET)
	public String updateForm(@PathVariable long accountId, HttpServletRequest req, ModelMap model) {
		
		Account a = this.accountService.get(accountId);
		getHistory(req).setLastAccount(a);
		model.addAttribute("_account", a);
		
		/* Cater for possibility that an old savings account did not have a
		 * corresponding savings record in the db.
		 */
		model.addAttribute("_savings", a.isSavings() ? a : new SavingsAccount());
		
		model.addAttribute("_formMode", "update");
		model.addAttribute("_numDeletableTransactions", this.transactionService.getNumTransactionsForAccount(accountId));
			
		List<String[]> list  = new ArrayList<String[]>();
		list.add(new String[] {"/account/list/savings", "List only savings"});		
		model.addAttribute("_menuadd", list);
		
		return "accountForm";
	}
	
	@RequestMapping(value="/update", method=RequestMethod.POST)
	public RedirectView update(HttpServletRequest req, ModelMap model) {
		
		String flash;	
		boolean isUpdateMode = req.getParameter("formMode").equals("update");
		String accountType = req.getParameter("type");
		boolean isSavingsAccount = accountType != null && accountType.equals("savings");
		Account a = isSavingsAccount ? new SavingsAccount() : new Account();
		
		a.
			setId(Long.valueOf(req.getParameter("id"))).
			setName(req.getParameter("name")).
			setType(accountType).
			setSortCode(req.getParameter("sortcode")).
			setAccountNo(req.getParameter("accountno")).
			setRollNo(req.getParameter("rollno")).
			setClosed(! req.getParameter("status").equals("open")).
			setOpeningBalance(Util.parsePounds(req.getParameter("opening"))).
			setNote(req.getParameter("note"));
		
		if (isSavingsAccount) {
			SavingsAccount sa = (SavingsAccount) a;
			sa.
				setMatures(Util.parseSimpleDate(req.getParameter("matures"))). 
				setAccess(req.getParameter("access")).
				setSchedule(req.getParameter("schedule")).
				setOwner(req.getParameter("owner")).
				setRate(req.getParameter("rate"));
		}
		
		try {
			this.accountService.save(a);
			flash = String.format("success|Account successfully %s", isUpdateMode ? "updated" : "added");
		}
		catch (Exception e) {
			String err = String.format("Failed to %s account", isUpdateMode ? "update" : "add new");
			flash = String.format("failure|%s", err);
			LOG.error(String.format("%s: %s", err, e.getMessage()));
		}
	
		return new RedirectView(String.format("%s/account/form/%d?flash=%s", 
				req.getContextPath(), a.getId(), Util.encodeUrl(flash)));
	}
	
	@RequestMapping(value="/delete/{accountId}", method=RequestMethod.GET)
	public RedirectView delete(@PathVariable long accountId, HttpServletRequest req, ModelMap model) {
		
		String flash;		
		User u = getUser(req);
		long numDeletables = this.transactionService.getNumTransactionsForAccount(accountId);
		
		if (u.isAdmin() || numDeletables == 0) {		
			try {
				this.accountService.delete(accountId);
				flash="success|Account successfully deleted";
			}
			catch (Exception e) {
				flash = "failure|Failed to delete account";		
			}
		}
		else {
			flash = "failure|Failed to delete account - authorisation failure";		
		}
		
		return new RedirectView(String.format("%s/account/list?flash=%s", 
				req.getContextPath(), Util.encodeUrl(flash)));
	}	

	
	@RequestMapping(value="/balancer", method=RequestMethod.GET)
	public RedirectView balancer(HttpServletRequest req) {
		
		String flash = null;		
		User u = getUser(req);
		
		if (! u.isAdmin()) {
			flash = "failure|This is an admin function";
		}
		else {
			try {
				int num = this.accountService.resetBalances();
				flash = String.format("success|%d account balances required reset", num);
			}
			catch (Exception e) {
				flash = "failure|Failed to re-calculate account balances";
				LOG.error(flash, e);
			}
		}
		
		return new RedirectView(String.format("%s/?flash=%s", 
				req.getContextPath(), Util.encodeUrl(flash)));
	}	
}