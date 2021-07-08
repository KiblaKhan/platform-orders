package com.tgcs.ecp.orders.mapper;

import com.tgcs.ecp.orders.domain.valueobjects.EntryMethodEnum;
import com.tgcs.ecp.orders.mapper.mapstruct.EntryMethodMapperMapstruct;
import com.tgcs.ecp.orders.mapper.mapstruct.EntryMethodMapperMapstructImpl;
import com.tgcs.ecp.orders.model.EntryMethodDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest(classes = { EntryMethodMapperMapstructImpl.class })
public class EntryMethodMapperTest
{
  @Autowired
  EntryMethodMapperMapstruct mapper;

  @Test
  public void mapperEnumToDtoTest()
  {
    EntryMethodDto entryMethodDto = mapper.convertToDto(EntryMethodEnum.SCANNED);
    assertEquals(EntryMethodDto.SCANNED, entryMethodDto);

    entryMethodDto = mapper.convertToDto(EntryMethodEnum.MANUAL);
    assertEquals(EntryMethodDto.MANUAL, entryMethodDto);

    entryMethodDto = mapper.convertToDto(EntryMethodEnum.AUTOMATIC);
    assertEquals(EntryMethodDto.AUTOMATIC, entryMethodDto);

    entryMethodDto = mapper.convertToDto(EntryMethodEnum.PRESET);
    assertEquals(EntryMethodDto.PRESET, entryMethodDto);

    entryMethodDto = mapper.convertToDto(null);
    assertNull(entryMethodDto);
  }

  @Test
  public void mapperEnumToEntityTest()
  {
    EntryMethodEnum entryMethodEnum = mapper.convertToEntity(EntryMethodDto.SCANNED);
    assertEquals(EntryMethodEnum.SCANNED, entryMethodEnum);

    entryMethodEnum = mapper.convertToEntity(EntryMethodDto.MANUAL);
    assertEquals(EntryMethodEnum.MANUAL, entryMethodEnum);

    entryMethodEnum = mapper.convertToEntity(EntryMethodDto.AUTOMATIC);
    assertEquals(EntryMethodEnum.AUTOMATIC, entryMethodEnum);

    entryMethodEnum = mapper.convertToEntity(EntryMethodDto.PRESET);
    assertEquals(EntryMethodEnum.PRESET, entryMethodEnum);

    entryMethodEnum = mapper.convertToEntity(null);
    assertNull(entryMethodEnum);
  }
}
