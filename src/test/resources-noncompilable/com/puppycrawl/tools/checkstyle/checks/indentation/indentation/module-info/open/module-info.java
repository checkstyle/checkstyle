  open module com.example.app {                                         //indent:2 exp:0 warn
    requires java.base;                                                 //indent:4 exp:4
  exports com.example.api;                                              //indent:2 exp:4 warn
    uses com.example.api.Service;                                       //indent:4 exp:4
  }                                                                     //indent:2 exp:0 warn
