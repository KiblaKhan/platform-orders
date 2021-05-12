![logo](assets/img/banner_top.png)

## Orders

### Service Dependencies

The `Orders` service will depends on other services in the future, like the `Items` service for retrieving items,
the `Price` services to retrieve prices, et cetera.

The current implementation is using some mock-up implementations for the aforementioned services.

We are currently __not using__ a messaging framework for intra-services communication, so no dependencies on that side, __yet__.

The only prerequisite at the moment is the existence of a **MongoDB instance** accessible from the orders service.

### Startup parameters and  default port

The required startup parameters are the configuration options needed for specifying connectivity to the MongoDB instance.
Default values are specified in the provided `mongodb` profile, shipped by default in all the generated services.

If starting the application via docker, additional options can be provided by using the `JAVA_OPTS` env variable.

The service is running on port `8080`.

### Docker-compose
This is a sample `docker-compose` file to start the `Orders` service and `MongoDB` database.

Some notes about the compose file:

_MongoDB_
* In the example we used a port different from default just to highlights how to set it up 
  (27117 instead of default 27017).
* Two volumes are specified for persisting db data, but are managed by docker,
  not actual bind mounts to the filesystem.
* The example is starting the mongodb container with a root username and password,
  that are going to be used also by the orders service itself.

_Orders_
* The most important env variable is JAVA_OPTS, to provide the application the profile to use.
* Mongodb properties can be set the same way
* For MONGODB_ADDRESS we tried using the `hostname` specified in the compose file for mongodb,
  but with no success. We had to use the IP address of the machine that is running the 
  docker stack for it to work.

docker-compose.yaml
```yaml
version: "3.7"
services:

  mongodb:
    image: mongo:latest
    container_name: mongodb
    hostname: mongodb
    restart: unless-stopped
    ports:
      - 27117:27017
    environment:
      - MONGO_INITDB_DATABASE=ecp
      - MONGO_INITDB_ROOT_USERNAME=conn_ecp
      - MONGO_INITDB_ROOT_PASSWORD=ecp123456
    volumes:
      - ecp_db_data:/data/db
      - ecp_db_config_data:/data/configdb


  orders:
    image: orders:latest
    container_name: ecp-orders
    hostname: ecp-orders
    restart: unless-stopped
    ports:
      - 8080:8080
    environment:
      - MONGODB_ADDRESS=x.y.z.k
      - MONGODB_PORT=27117
      - MONGODB_DATABASE=ecp
      - MONGODB_USERNAME=conn_ecp
      - MONGODB_PASSWORD=ecp123456
      - JAVA_OPTS=-Dspring.profiles.active=mongodb

volumes:
  ecp_db_data:
  ecp_db_config_data:

```