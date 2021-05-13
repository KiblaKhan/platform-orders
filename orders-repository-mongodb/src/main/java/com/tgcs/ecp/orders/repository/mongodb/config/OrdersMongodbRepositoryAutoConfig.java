package com.tgcs.ecp.orders.repository.mongodb.config;

import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import com.tgcs.ecp.orders.mapper.OrderMapper;
import com.tgcs.ecp.orders.mapper.TenderMapper;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import com.tgcs.ecp.orders.repository.TenderRepository;
import com.tgcs.ecp.orders.repository.mongodb.DummyTenderRepositoryImpl;
import com.tgcs.ecp.orders.repository.mongodb.MongoStringIdGeneratorImpl;
import com.tgcs.ecp.orders.repository.mongodb.OrdersRepositoryImpl;
import com.tgcs.ecp.orders.repository.mongodb.SpringDataOrdersRepository;
import com.tgcs.ecp.orders.repository.mongodb.SpringDataTenderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Date;

@EnableMongoAuditing()
@EnableMongoRepositories("com.tgcs.ecp.orders.repository.mongodb")
@Configuration
public class OrdersMongodbRepositoryAutoConfig
{
  private static final Logger logger = LoggerFactory.getLogger(OrdersMongodbRepositoryAutoConfig.class);

  @Bean
  StringIdGenerator stringIdGenerator()
  {
    return new MongoStringIdGeneratorImpl();
  }

  @Bean
  OrdersRepository ordersRepository(SpringDataOrdersRepository repository, OrderMapper mapper)
  {
    logger.debug("Creating Mongodb OrdersRepository");
    return new OrdersRepositoryImpl(repository, mapper);
  }

  // TODO: these kind of custom conversions that apply to all services should be moved to a common framework layer. See B-61621
  @Bean
  public MongoCustomConversions mongoCustomConversions()
  {
    return new MongoCustomConversions(Arrays.asList(
        new OffsetDateTimeReadConverter(),
        new OffsetDateTimeWriteConverter()
    ));
  }

  static class OffsetDateTimeWriteConverter implements Converter<OffsetDateTime, Date>
  {

    @Override
    public Date convert(OffsetDateTime source)
    {
      return source == null ? null : Date.from(source.toInstant().atZone(ZoneOffset.UTC).toInstant());
    }
  }

  static class OffsetDateTimeReadConverter implements Converter<Date, OffsetDateTime>
  {

    @Override
    public OffsetDateTime convert(Date source)
    {
      return source == null ? null : source.toInstant().atOffset(ZoneOffset.UTC);
    }
  }

  @Bean
  TenderRepository tenderRepository(SpringDataTenderRepository repository, TenderMapper tenderMapper)
  {
    logger.debug("Creating Mongodb OrdersRepository");
    return new DummyTenderRepositoryImpl(repository, tenderMapper);
  }
}
