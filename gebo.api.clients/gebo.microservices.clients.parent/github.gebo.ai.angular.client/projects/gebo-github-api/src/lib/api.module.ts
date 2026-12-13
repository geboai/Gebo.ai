import { NgModule, ModuleWithProviders, SkipSelf, Optional } from '@angular/core';
import { Configuration } from './configuration';
import { HttpClient } from '@angular/common/http';


import { ContentsResetControllerService } from './api/contentsResetController.service';
import { DocumentContentStreamerControllerService } from './api/documentContentStreamerController.service';
import { GeboAngularFormGroupMetaInfoControllerService } from './api/geboAngularFormGroupMetaInfoController.service';
import { GenericalPublisherControllerService } from './api/genericalPublisherController.service';
import { GitHubBrowsingControllerService } from './api/gitHubBrowsingController.service';
import { GitHubCodeSearchServiceControllerService } from './api/gitHubCodeSearchServiceController.service';
import { GitHubDiscussionsSearchServiceControllerService } from './api/gitHubDiscussionsSearchServiceController.service';
import { GitHubIssuesSearchServiceControllerService } from './api/gitHubIssuesSearchServiceController.service';
import { GitHubSystemsControllerService } from './api/gitHubSystemsController.service';
import { InternalMessagingTopologyControllerService } from './api/internalMessagingTopologyController.service';
import { JobLauncherControllerService } from './api/jobLauncherController.service';

@NgModule({
  imports:      [],
  declarations: [],
  exports:      [],
  providers: [
    ContentsResetControllerService,
    DocumentContentStreamerControllerService,
    GeboAngularFormGroupMetaInfoControllerService,
    GenericalPublisherControllerService,
    GitHubBrowsingControllerService,
    GitHubCodeSearchServiceControllerService,
    GitHubDiscussionsSearchServiceControllerService,
    GitHubIssuesSearchServiceControllerService,
    GitHubSystemsControllerService,
    InternalMessagingTopologyControllerService,
    JobLauncherControllerService ]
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
