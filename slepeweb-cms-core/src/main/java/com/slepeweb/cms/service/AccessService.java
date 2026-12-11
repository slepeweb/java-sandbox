package com.slepeweb.cms.service;

import java.util.List;
import com.slepeweb.cms.bean.AccessRule;

public interface AccessService {
	void delete(Long id);
	AccessRule get(Long id);
	List<AccessRule> getReadable(Long siteId);
	List<AccessRule> getWriteable(Long siteId);
	List<AccessRule> getReadable(Long siteId, boolean excludeDisabled);
	List<AccessRule> getWriteable(Long siteId, boolean excludeDisabled);
	AccessRule save(AccessRule ar);
	void reorder(Long id, int order);
}
