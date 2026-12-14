@Deprecated                                                             //indent:0 exp:0
module com.example.app {                                                //indent:0 exp:0
    requires java.base;                                                 //indent:4 exp:4
    requires transitive java.sql;                                       //indent:4 exp:4
    requires static java.desktop;                                       //indent:4 exp:4
    exports com.example.api;                                            //indent:4 exp:4
    exports com.example.spi to                                          //indent:4 exp:4
        java.logging,                                                   //indent:8 exp:8
        java.naming;                                                    //indent:8 exp:8
    exports com.example.impl to                                         //indent:4 exp:4
      java.logging;                                                     //indent:6 exp:8 warn
    opens com.example.model to                                          //indent:4 exp:4
        java.xml;                                                       //indent:8 exp:8
    opens com.example.view to                                           //indent:4 exp:4
      java.xml;                                                         //indent:6 exp:8 warn
    uses com.example.api.Service;                                       //indent:4 exp:4
  uses com.example.api.Plugin;                                          //indent:2 exp:4 warn
    provides com.example.api.Service with                               //indent:4 exp:4
        com.example.app.ServiceImpl,                                    //indent:8 exp:8
        com.example.app.OtherServiceImpl;                               //indent:8 exp:8
    provides com.example.api.Plugin with                                //indent:4 exp:4
      com.example.app.PluginImpl;                                       //indent:6 exp:8 warn
}                                                                       //indent:0 exp:0
