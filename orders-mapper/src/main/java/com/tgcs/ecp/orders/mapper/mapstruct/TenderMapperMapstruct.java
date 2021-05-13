package com.tgcs.ecp.orders.mapper.mapstruct;

import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.mapper.TenderMapper;
import com.tgcs.ecp.orders.model.NLSTextDto;
import com.tgcs.ecp.orders.model.TenderDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;

import java.util.ArrayList;
import java.util.List;


@Mapper(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public interface TenderMapperMapstruct extends TenderMapper
{
  @Mapping(target = "tenderId", source = "tenderId")
  TenderDto convertToDto(Tender tender);

  @Mapping(target = "tenderId", source = "tenderId")
  Tender convertToEntity(TenderDto tenderDto);

  @Mapping(target = "value", source = ".")
  default TenderId convertStringToTenderId(String value)
  {
    return new TenderId(value);
  }

  @Mapping(target = ".", source = "value")
  default String convertTenderIdToString(TenderId value)
  {
    return value.getValue();
  }

  // region NLSText

  default List<NLSTextDto> mapNlsToDto(NLSText value)
  {
    var list =  new ArrayList<NLSTextDto>();

    if (value != null)
    {
      value.getTranslations()
              .forEach(x -> list.add(NLSTextDto.builder().text(x.getText()).languageCode(x.getLocale()).build()));
    }

    return list;
  }

  default NLSText mapNlsDtoToNls(List<NLSTextDto> value)
  {
    var response = NLSText.newBuilder().build();

    value.forEach(x -> response.addTranslation(x.getLanguageCode(), x.getText()));

    return response;
  }

  //endregion

}
