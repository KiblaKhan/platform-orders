package com.tgcs.ecp.orders.mapper;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import com.tgcs.ecp.orders.domain.ids.TenderId;
import com.tgcs.ecp.orders.domain.valueobjects.NLSText;
import com.tgcs.ecp.orders.domain.valueobjects.Tender;
import com.tgcs.ecp.orders.mapper.mapstruct.TenderMapperMapstructImpl;
import com.tgcs.ecp.orders.model.TenderDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@EnableAutoConfiguration
@MockBeans({
        @MockBean(ItemService.class),
        @MockBean(PriceService.class),
        @MockBean(TenderService.class)
})
@ExtendWith(SpringExtension.class)
public class TenderMapperTest
{

  private static final String enLocale = "en";
  private static final String tenderDescription = "Dinero de ECP";
  private static final String tenderId = "39";
  private static final String currencyCode = "MAD";
  private static final HashMap<String, Object> additional = new HashMap<>()
  {{
    put("test", "ciao");
  }};
  private static final List<String> alias = new ArrayList<>()
  {{
    add("123456");
  }};

  @MockBean
  StringIdGenerator stringIdGenerator;

  @Autowired
  TenderMapperMapstructImpl mapper;

  @Test
  public void convertToDtoTest()
  {
    var tender = Tender.newBuilder()
            .description((NLSText.newBuilder().build().addTranslation(enLocale, tenderDescription)))
            .tenderId(new TenderId(tenderId))
            .currencyCode(currencyCode)
            .attributes(additional)
            .build();

    var tenderDto = mapper.convertToDto(tender);
    assertNotNull(tenderDto);

  }

  @Test
  public void convertToEntityTest()
  {
    var tenderDto = TenderDto.builder()
            .tenderId(tenderId)
            .description(List.of(com.tgcs.ecp.orders.model.NLSTextDto.builder().languageCode(enLocale).text(tenderDescription).build()))
            .currencyCode(currencyCode)
            .attributes(additional)
            .build();

    var tenderEntity = mapper.convertToEntity(tenderDto);

    assertNotNull(tenderEntity);

  }

}
