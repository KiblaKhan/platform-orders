package com.tgcs.ecp.orders.mapper.mapstruct;

import com.tgcs.ecp.orders.domain.valueobjects.EntryMethodEnum;
import com.tgcs.ecp.orders.model.EntryMethodDto;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.ValueMapping;

@Mapper(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public interface EntryMethodMapperMapstruct
{
  @ValueMapping(target = "SCANNED", source = "<NULL>")
  EntryMethodDto convertToDto(EntryMethodEnum entryMethod);

  @ValueMapping(target = "SCANNED", source = "<NULL>")
  EntryMethodEnum convertToEntity(EntryMethodDto entryMethod);
}
