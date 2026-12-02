![](https://dev.lutece.paris.fr/jenkins/buildStatus/icon?job=gru-library-identityquality-deploy)
[![Alerte](https://dev.lutece.paris.fr/sonar/api/project_badges/measure?project=fr.paris.lutece.plugins%3Alibrary-identityquality&metric=alert_status)](https://dev.lutece.paris.fr/sonar/dashboard?id=fr.paris.lutece.plugins%3Alibrary-identityquality)
[![Line of code](https://dev.lutece.paris.fr/sonar/api/project_badges/measure?project=fr.paris.lutece.plugins%3Alibrary-identityquality&metric=ncloc)](https://dev.lutece.paris.fr/sonar/dashboard?id=fr.paris.lutece.plugins%3Alibrary-identityquality)
[![Coverage](https://dev.lutece.paris.fr/sonar/api/project_badges/measure?project=fr.paris.lutece.plugins%3Alibrary-identityquality&metric=coverage)](https://dev.lutece.paris.fr/sonar/dashboard?id=fr.paris.lutece.plugins%3Alibrary-identityquality)

# Library Identityquality

## Introduction

Cette librairie fournit des services pour communiquer avec l'API REST d'Identity Store Quality.

Pour plus d'information, la documentation de la librairie est disponible sur le [wiki officiel](https://lutece.paris.fr/support/wiki/gru-library-identityquality.html).

## Services

Le service principal est `fr.paris.lutece.plugins.identityquality.v3.web.service.IdentityQualityService` , qui fournit les m&eacute;thodes permettant d'appeler Identity Store Quality.

Ces m&eacute;thodes sont implémentées par le service de transport REST `fr.paris.lutece.plugins.identityquality.v3.web.rs.service.IdentityQualityTransportRest` .

Il requiert une impl&eacute;mentation de `fr.paris.lutece.plugins.identityquality.v3.web.service.IHttpTransportProvider` pour d&eacute;finir le transport HTTP. Deux impl&eacute;mentations de cette interface sont pr&eacute;sentes dans cette librairie :
 
*  `fr.paris.lutece.plugins.identityquality.v3.web.rs.service.HttpAccessTransport` , qui utilise des requ&ecirc;tes simples
*  `fr.paris.lutece.plugins.identityquality.v3.web.rs.service.HttpApiManagerAccessTransport` , qui utilise l'ApiManager pour s&eacute;curiser les requ&ecirc;tes&agrave; l'API (en utilisant des tokens)


Ces deux impl&eacute;mentations ont besoin de la d&eacute;finition de l'URL vers le service d'Identity Store.
 
*  `apiEndPointUrl` , l'URL de l'endpoint de l'Identity store.


Pour utiliser `HttpApiManagerAccessTransport` , deux paramètres supplémentaires sont requis:
 
*  `accessManagerEndPointUrl` , l'URL de l'endpoint de l'API manager pour récupérer le token.
*  `accessManagerCredentials` , les credentials permettant d'accéder à l'API manager pour récupérer le token.


## Configuration avec un producteur CDI

Le plugin qui utilise la librairie déclare un producteur CDI pour `IdentityQualityService` : il crée le transport HTTP (`HttpAccessTransport`, ou `HttpApiManagerAccessTransport` avec ses propriétés d'access manager), l'encapsule dans `IdentityQualityTransportRest` et le passe au service. Les valeurs sont lues dans les propriétés du plugin avec `@ConfigProperty`. Voici un exemple avec le transport HTTP `HttpApiManagerAccessTransport` :

```
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import org.eclipse.microprofile.config.inject.ConfigProperty;
...
@ApplicationScoped
public class IdentityQualityServiceProducer
{
    @Produces
    @ApplicationScoped
    @Named( "myplugin.identityQualityService" )
    public IdentityQualityService produce(
            @ConfigProperty( name = "myplugin.identitystore.apiEndPointUrl" ) String strApiEndPointUrl,
            @ConfigProperty( name = "myplugin.identitystore.accessManagerEndPointUrl" ) String strAccessManagerEndPointUrl,
            @ConfigProperty( name = "myplugin.identitystore.accessManagerCredentials" ) String strAccessManagerCredentials )
    {
        final HttpApiManagerAccessTransport httpTransport = new HttpApiManagerAccessTransport( );
        httpTransport.setApiEndPointUrl( strApiEndPointUrl );
        httpTransport.setAccessManagerEndPointUrl( strAccessManagerEndPointUrl );
        httpTransport.setAccessManagerCredentials( strAccessManagerCredentials );
        return new IdentityQualityService( new IdentityQualityTransportRest( httpTransport ) );
    }
}
```

Le service est ensuite injecté là où il est utilisé :

```
@Inject
@Named( "myplugin.identityQualityService" )
private IdentityQualityService _serviceQuality;
```

## Configuration in Java code

Le service peut&ecirc;tre directement cr&eacute;&eacute; dans le code Java. Voici un exemple avec le transport HTTP `HttpApiManagerAccessTransport` (le m&ecirc;me m&eacute;canisme peut&ecirc;tre appliqu&eacute; pour le transport HTTP `HttpAccessTransport` ).

Premi&egrave;rement, d&eacute;finir les cl&eacute;s suivantes dans un fichier de propri&eacute;t&eacute;s :
```

myplugin.identitystore.ApiEndPointUrl=http://mydomain.com/url/to/apimanager/api/identitystore
myplugin.identitystore.accessManagerEndPointUrl=http://mydomain.com/url/to/apimanager/token
myplugin.identitystore.accessManagerCredentials=your_private_key
                        
```


Then, add the following code in the Java code:
```

...
private static final String PROPERTY_GRU_ENDPOINT_IDENTITYQUALITY = "myplugin.identitystore.ApiEndPointUrl";
private static final String PROPERTY_GRU_ENDPOINT_TOKEN = "myplugin.identitystore.accessManagerEndPointUrl";
private static final String PROPERTY_GRU_APIMANAGER_CREDENTIALS = "myplugin.identitystore.accessManagerCredentials";
...
final IdentityTransportApiManagerRest apiManagerTransport = new IdentityTransportApiManagerRest(  );
apiManagerTransport.setIdentityStoreEndPoint( AppPropertiesService.getProperty( PROPERTY_GRU_ENDPOINT_IDENTITYQUALITY ) );
apiManagerTransport.setApiManagerEndPoint( AppPropertiesService.getProperty( PROPERTY_GRU_ENDPOINT_TOKEN ) );
apiManagerTransport.setApiManagerCredentials( AppPropertiesService.getProperty( PROPERTY_GRU_APIMANAGER_CREDENTIALS ) );

final IdentityQualityService identityService = new IdentityQualityService( apiManagerTransport );
...
                        
```



[Maven documentation and reports](https://dev.lutece.paris.fr/plugins/library-identityquality/)



 *generated by [xdoc2md](https://github.com/lutece-platform/tools-maven-xdoc2md-plugin) - do not edit directly.*