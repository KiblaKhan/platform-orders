package com.tgcs.ecp.orders.mapper.mapstruct;

import com.tgcs.ecp.orders.domain.valueobjects.EntryMethod;
import com.tgcs.ecp.orders.model.EntryMethodDto;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueMappingStrategy;

@Mapper(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public interface EntryMethodMapperMapstruct
{
  EntryMethodDto convertToDto(EntryMethod entryMethod);

  EntryMethod convertToEntity(EntryMethodDto entryMethod);
}
