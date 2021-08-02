![logo](assets/img/banner_top.png)

## Orders

### Service dependencies

The `Orders` service will depend on other services in the future, like the `Items` service for retrieving items, et cetera.

The current implementation of the `ItemService` from the `order domain` is using an implementation which gets a `CatalogItem` via the `items` service API.

We are currently **not using** a messaging framework for intra-services communication, so no dependencies are required on that side.

The only prerequisite at the moment is the existence of a **MongoDB instance** accessible by the `Orders` service.

### Startup parameters and default port

| Environment variable name | Default value | Comment |
| --- | --- | --- |
| MONGODB_ADDRESS | localhost | `MongoDB` address. |
| MONGODB_PORT | 27017 | `MongoDB` port. |
| MONGODB_DATABASE | ecp | the name of the database used to persist the data. |
| MONGODB_USERNAME | conn_ecp | username for the database. |
| MONGODB_PASSWORD | ecp123456 | password for the user. |
| JAVA_OPTS |  | see below. |


| JAVA_OPTS | Default | Comment |
| --- | --- | --- |
| -Dspring.profiles.active= | default | add `mongodb` to load the profile for connecting to a `MongoDB` instance. <br/> add `noAuthentication` to disable Security, byPass need of JWT Bearer |
| -Dserver.port= | 8080 |Change the port the REST API is exposed on. <br /> E.g. `-Dserver.port=8088`  |
| -Dlogging.level.root= | info |Change the logging level of the service. Default level is *info*. <br /> Possible values are: *debug*, *warn*, *error*, etc. |
| -Dmanagement.endpoints.web.exposure.include= | health, info | To expose additional metrics endpoints. <br /> E.g. `health,info,metrics,prometheus,loggers` | 
| -Decp.security.jwt.resource | "ecp-service" | Name of current resource to extract Roles from JWT Bearer |
| -Decp.security.cors.origins | ['*'] | String array of accepted domains |
| -Decp.security.cors.methods | "OPTIONS,GET,POST,PUT,DELETE" | Separated comma string of HTTP Method |
| -Decp.security.cors.headers | "*" | Separated comma string of HTTP Header  |
| -Decp.security.cors.maxAge | 8000 |  Indicates how long the results of a preflight request |
| -Decp.security.cors.allowCredentials | true | Authorize to expose credentials in browser |
| -Decp.items.client.port | 8080 | The port of the items HTTP service |
| -Decp.items.client.address | http://localhost | The protocol and host of the items HTTP service |

### Docker Compose
This is a sample `docker-compose` file to start the `Orders` service and `MongoDB` database.
Replace the `MONGODB_ADDRESS` variable with the correct one for your environment.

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
      - 27017:27017
    environment:
      - MONGO_INITDB_DATABASE=ecp
      - MONGO_INITDB_ROOT_USERNAME=conn_ecp
      - MONGO_INITDB_ROOT_PASSWORD=ecp123456
    volumes:
      - ecp_db_data:/data/db
      - ecp_db_config_data:/data/configdb
    networks:
      ecp:
        aliases:
          - ecp-mongodb

  orders:
    image: orders:latest
    container_name: ecp-orders
    hostname: ecp-orders
    restart: unless-stopped
    ports:
      - 8080:8080
    environment:
      - MONGODB_ADDRESS=ecp-mongodb
      - MONGODB_PORT=27017
      - MONGODB_DATABASE=ecp
      - MONGODB_USERNAME=conn_ecp
      - MONGODB_PASSWORD=ecp123456
      - MONGODB_AUTH_DB=admin
      - JAVA_OPTS=-Dspring.profiles.active=mongodb
    networks:
      ecp:
        aliases:
          - ecp-orders

networks:
  ecp:

volumes:
  ecp_db_data:
  ecp_db_config_data:
```
