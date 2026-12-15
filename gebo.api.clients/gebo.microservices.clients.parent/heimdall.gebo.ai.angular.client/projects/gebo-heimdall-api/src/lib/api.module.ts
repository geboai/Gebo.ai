import { NgModule, ModuleWithProviders, SkipSelf, Optional } from '@angular/core';
import { Configuration } from './configuration';
import { HttpClient } from '@angular/common/http';


import { AclEntriesControllerService } from './api/aclEntriesController.service';
import { AuthControllerService } from './api/authController.service';
import { AuthProvidersControllerService } from './api/authProvidersController.service';
import { GeboAngularFormGroupMetaInfoControllerService } from './api/geboAngularFormGroupMetaInfoController.service';
import { GeboFastInstallationSetupControllerService } from './api/geboFastInstallationSetupController.service';
import { GeboFastWorkFolderSetupControllerService } from './api/geboFastWorkFolderSetupController.service';
import { GeneratedAdminApiKeyControllerService } from './api/generatedAdminApiKeyController.service';
import { GeneratedUserApiKeyControllerService } from './api/generatedUserApiKeyController.service';
import { InstallationClusterControllerService } from './api/installationClusterController.service';
import { InternalMessagingTopologyControllerService } from './api/internalMessagingTopologyController.service';
import { NotificationsAdminControllerService } from './api/notificationsAdminController.service';
import { NotificationsControllerService } from './api/notificationsController.service';
import { OAuth2AdminControllerService } from './api/oAuth2AdminController.service';
import { Oauth2ModuleStatusControllerService } from './api/oauth2ModuleStatusController.service';
import { SecretsControllerService } from './api/secretsController.service';
import { SecurityHeaderDataCompletionControllerService } from './api/securityHeaderDataCompletionController.service';
import { SessionControllerService } from './api/sessionController.service';
import { SessionsAdminControllerService } from './api/sessionsAdminController.service';
import { SystemMessagesAdminControllerService } from './api/systemMessagesAdminController.service';
import { SystemMessagesControllerService } from './api/systemMessagesController.service';
import { TokenRenewControllerService } from './api/tokenRenewController.service';
import { UserControllerService } from './api/userController.service';
import { UserWorkflowsControllerService } from './api/userWorkflowsController.service';
import { UsersAdminControllerService } from './api/usersAdminController.service';

@NgModule({
  imports:      [],
  declarations: [],
  exports:      [],
  providers: [
    AclEntriesControllerService,
    AuthControllerService,
    AuthProvidersControllerService,
    GeboAngularFormGroupMetaInfoControllerService,
    GeboFastInstallationSetupControllerService,
    GeboFastWorkFolderSetupControllerService,
    GeneratedAdminApiKeyControllerService,
    GeneratedUserApiKeyControllerService,
    InstallationClusterControllerService,
    InternalMessagingTopologyControllerService,
    NotificationsAdminControllerService,
    NotificationsControllerService,
    OAuth2AdminControllerService,
    Oauth2ModuleStatusControllerService,
    SecretsControllerService,
    SecurityHeaderDataCompletionControllerService,
    SessionControllerService,
    SessionsAdminControllerService,
    SystemMessagesAdminControllerService,
    SystemMessagesControllerService,
    TokenRenewControllerService,
    UserControllerService,
    UserWorkflowsControllerService,
    UsersAdminControllerService ]
})
export class ApiModule {
    public static forRoot(configurationFactory: () => Configuration): ModuleWithProviders<ApiModule> {
        return {
            ngModule: ApiModule,
            providers: [ { provide: Configuration, useFactory: configurationFactory } ]
        };
    }

    constructor( @Optional() @SkipSelf() parentModule: ApiModule,
                 @Optional() http: HttpClient) {
        if (parentModule) {
            throw new Error('ApiModule is already loaded. Import in your base AppModule only.');
        }
        if (!http) {
            throw new Error('You need to import the HttpClientModule in your AppModule! \n' +
            'See also https://github.com/angular/angular/issues/20575');
        }
    }
}
