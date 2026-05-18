package com.toltect.hotelplatform.property.domain.port.in;

import com.toltect.hotelplatform.property.application.dto.PropertyInventoryShareDto;
import com.toltect.hotelplatform.property.domain.model.InventoryShareType;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ManageInventoryShareUseCase {
    PropertyInventoryShareDto createShare(UUID sourcePropertyId, UUID targetPropertyId,
                                          String roomTypeCode, int allotment,
                                          InventoryShareType shareType,
                                          LocalDate effectiveFrom, LocalDate effectiveTo);
    List<PropertyInventoryShareDto> listActiveShares(UUID propertyId);
    List<PropertyInventoryShareDto> listAllSharesBySource(UUID sourcePropertyId);
    List<PropertyInventoryShareDto> listAllSharesByTarget(UUID targetPropertyId);
}
