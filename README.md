# SP6x1E-Data

This repo contains the characteristic value data for controlling SP621E/SP611E controllers.

The service and characteristic UUIDs can be found in the [SP6x1EDataProvider](src/SP6x1EDataProvider.kt) class. You can
use either `WRITE_TYPE_DEFAULT` or `WRITE_TYPE_NO_RESPONSE`

<b>Please note: If the controller is in either pattern or microphone mode then you end that mode before setting a single 
color.</b>