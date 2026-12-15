<%@ tag %><%@ 
	attribute name="personal" required="false" rtexprvalue="true" type="java.lang.String" %><%@ 
	include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>

<cms:debug><!-- tags/cms/admin/userForm.tag --></cms:debug>

<div id="user-form" <c:if test="${empty personal}">class="invis"</c:if>>

	<hr />
	<h2></h2>
	
	<div class="ff">
		<label>Alias:</label>
		<div class="inputs"><input type="text" name="alias" value="" /> <span class="mandatory">*</span></div>
	</div>
	
	<div class="ff">
		<label>First name:</label>
		<div class="inputs"><input type="text" name="firstname" autocomplete="off" value="" /> <span class="mandatory">*</span></div>
	</div>
	
	<div class="ff">
		<label>Last name:</label>
		<div class="inputs"><input type="text" name="lastname" autocomplete="off" value="" /> <span class="mandatory">*</span></div>
	</div>
	
	<div class="ff">
		<label>Email:</label>
		<div class="inputs"><input type="text" name="email" autocomplete="off" value="" /> <span class="mandatory">*</span></div>
	</div>
	
	<div class="ff">
		<label>Phone:</label>
		<div class="inputs"><input type="text" name="phone" autocomplete="off" value="" /></div>
	</div>
	
	<div class="ff">
		<label>Password:</label>
		<div class="inputs"><input type="password" name="password" autocomplete="off" value="" /></div>
	</div>
	
	<div class="ff">
		<label>Editor? :</label>
		<div class="inputs"><input class="admin-only" disabled type="checkbox" name="editor" autocomplete="off" /></div>
	</div>
	
	<div class="ff">
		<label>Enabled? :</label>
		<div class="inputs"><input class="admin-only" disabled type="checkbox" name="enabled" autocomplete="off" /></div>
	</div>
	
	<hr />
	
	<div id="qanda-wrapper">
		<p>Please complete at least 2 questions and answers. This is essential should you forget your password and try to
			create a new one.</p>
		
		<c:forEach begin="0" end="2" var="_i">
			<c:set var="_j" value="${_i + 1}" />
			
			<div class="ff">
				<label>Question #${_j}:</label>
				<div class="inputs"><input type="text" name="q${_i}" autocomplete="off" value="" /></div>
			</div>
			
			<div class="ff">
				<label>Answer #${_j}:</label>
				<div class="inputs"><input type="text" name="a${_i}" autocomplete="off" value="" /></div>
			</div>
			
			<hr />
		</c:forEach>
	</div>
				
	<div class="button-set">
		<button class="action" value="commit">Commit</button>
		<button class="reset" value="cancel">Hide</button>
	</div>

</div>