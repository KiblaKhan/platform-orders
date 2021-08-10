package com.tgcs.ecp.orders.mapper;

import com.tgcs.ecp.orders.domain.valueobjects.EntryMethod;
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
    EntryMethodDto entryMethodDto = mapper.convertToDto(EntryMethod.SCANNED);
    assertEquals(EntryMethodDto.SCANNED, entryMethodDto);

    entryMethodDto = mapper.convertToDto(EntryMethod.MANUAL);
    assertEquals(EntryMethodDto.MANUAL, entryMethodDto);

    entryMethodDto = mapper.convertToDto(EntryMethod.AUTOMATIC);
    assertEquals(EntryMethodDto.AUTOMATIC, entryMethodDto);

    entryMethodDto = mapper.convertToDto(EntryMethod.PRESET);
    assertEquals(EntryMethodDto.PRESET, entryMethodDto);

    entryMethodDto = mapper.convertToDto(null);
    assertNull(entryMethodDto);
  }

  @Test
  public void mapperEnumToEntityTest()
  {
    EntryMethod entryMethod = mapper.convertToEntity(EntryMethodDto.SCANNED);
    assertEquals(EntryMethod.SCANNED, entryMethod);

    entryMethod = mapper.convertToEntity(EntryMethodDto.MANUAL);
    assertEquals(EntryMethod.MANUAL, entryMethod);

    entryMethod = mapper.convertToEntity(EntryMethodDto.AUTOMATIC);
    assertEquals(EntryMethod.AUTOMATIC, entryMethod);

    entryMethod = mapper.convertToEntity(EntryMethodDto.PRESET);
    assertEquals(EntryMethod.PRESET, entryMethod);

    entryMethod = mapper.convertToEntity(null);
    assertNull(entryMethod);
  }
}
