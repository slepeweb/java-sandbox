<%@ tag %><%@ 
	include file="/WEB-INF/jsp/adminTagDirectives.jsp" %>

<cms:debug><!-- tags/cms/admin/accessForm.tag --></cms:debug>

<div id="access-form" class="invis">

	<hr />
	<h2></h2>

	<div class="ff">
		<label>Mode:</label>
		<div class="inputs">
			<p class="tight-para"><input type="radio" name="mode" autocomplete="off" value="r" /><span class="radio-label">Site visitor</span></p>
			<p class="tight-para"><input type="radio" name="mode" autocomplete="off" value="w" /><span class="radio-label">Content editor</span></p>
		</div>
	</div>
	
	<div class="ff">
		<label>Enabled? :</label>
		<div class="inputs"><input type="checkbox" name="enabled" autocomplete="off" /></div>
	</div>

	<div class="ff">
		<label>Name:</label>
		<div class="inputs"><input type="text" name="name" autocomplete="off" value="" /> <span class="mandatory">*</span></div>
	</div>
	
	<p>
		Now identify zero or more match parameters against which an item is tested for access. 
		Each parameter is a regular expression.
	</p>
	
	<div class="ff">
		<label>Tags:</label>
		<div class="inputs"><input type="text" name="tagPattern" autocomplete="off" value="" /></div>
	</div>
	
	<div class="ff">
		<label>Types:</label>
		<div class="inputs"><input type="text" name="typePattern" autocomplete="off" value="" /></div>
	</div>
	
	<div class="ff">
		<label>Templates:</label>
		<div class="inputs"><input type="text" name="templatePattern" autocomplete="off" value="" /></div>
	</div>
	
	<div class="ff">
		<label>Item paths:</label>
		<div class="inputs"><input type="text" name="itemPathPattern" autocomplete="off" value="" /></div>
	</div>
	
	<div class="ff">
		<label>Owners:</label>
		<div class="inputs"><input type="text" name="ownerIdPattern" autocomplete="off" /></div>
	</div>
	
	<div class="ff">
		<label>Roles:</label>
		<div class="inputs"><input type="text" name="rolePattern" autocomplete="off" /></div>
	</div>
	
	<div class="ff">
		<label>Grant:</label>
		<div class="inputs">
			<p class="tight-para"><input type="radio" name="access" value="-1" /><span class="radio-label">Denied</span></p>
			<p class="tight-para"><input type="radio" name="access" value="0" /><span class="radio-label">Provisional grant</span></p>
			<p class="tight-para"><input type="radio" name="access" value="1" /><span class="radio-label">Granted</span></p>
		</div>
	</div>
					
	<div class="button-set">
		<button class="action" value="commit">Commit</button>
		<button class="reset" value="reset">Hide</button>
	</div>

</div>