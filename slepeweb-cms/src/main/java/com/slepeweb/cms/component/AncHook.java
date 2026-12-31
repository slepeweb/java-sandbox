package com.slepeweb.cms.component;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.slepeweb.cms.bean.FieldForType;
import com.slepeweb.cms.bean.Item;
import com.slepeweb.cms.bean.LinkName;
import com.slepeweb.cms.bean.LinkType;
import com.slepeweb.cms.bean.guidance.IGuidance;
import com.slepeweb.cms.constant.FieldName;
import com.slepeweb.cms.service.FieldForTypeService;

public class AncHook extends NoHook {
	
	@Autowired private IGuidance ancPartnerLinkGuidance;
	@Autowired private FieldForTypeService fieldForTypeService;
	
	@Override
	public void addItemPost(Item i) {
		// Set surname to be the same as that of the parent
		Item parent = i.getOrthogonalParent();
		String surname = parent.getFieldValue(FieldName.LASTNAME);
		i.setFieldValue(FieldName.LASTNAME, surname);
		
		// Use item name to guess firstname and middlenames
		String[] nameParts = i.getName().split("\\s");
		i.setFieldValue(FieldName.FIRSTNAME, nameParts[0]);
		
		if (nameParts.length > 1) {
			StringBuilder sb = new StringBuilder();
			
			for (int j = 1; j < nameParts.length; j++) {
				if (! nameParts[j].equals(surname)) {
					if (sb.length() > 0) {
						sb.append(" ");
					}
					sb.append(nameParts[j]);
				}
			}
			
			i.setFieldValue(FieldName.MIDDLENAMES, sb.toString());
		}
		
		List<FieldForType> fields4Type = this.fieldForTypeService.getFieldsForType(i.getType().getId());
		boolean flag1 = false, flag2 = false, flag3 = false;
		
		for (FieldForType fft : fields4Type) {
			if (flag1 && flag2 && flag3) {
				break;
			}
			
			if (fft.getField().getVariable().equals(FieldName.CACHEABLE)) {
				i.setFieldValue(FieldName.CACHEABLE, "yes");
				flag1 = true;
			}
			else if (fft.getField().getVariable().equals(FieldName.HIDE_FROM_NAV)) {
				i.setFieldValue(FieldName.HIDE_FROM_NAV, "no");
				flag2 = true;
			}
			else if (fft.getField().getVariable().equals(FieldName.TITLE)) {
				i.setFieldValue("title", i.getName());
				flag3 = true;
			}
		}
		
		try {
			i.saveFieldValues();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}

	@Override
	public IGuidance getLinkDataGuidance(String type, String name) {
		if (type.equals(LinkType.relation) && name.equals(LinkName.partner)) {
			return this.ancPartnerLinkGuidance;
		}

		return null;
	}
}
