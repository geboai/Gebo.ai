import { Component, forwardRef, Injector, ChangeDetectionStrategy } from "@angular/core";
import { AbstractControl, FormArray, FormControl, FormGroup } from "@angular/forms";
import { ChatModelsControllerService, ConfigurationEntryGBaseChatModelConfig, DeepSearchConfig, DeepSearchDataSourceAccess, GBaseChatModelConfig, GBaseObject, GeboDeepSearchAdminControllerService, GObjectRefGBaseModelConfig, GroupInfo, UserInfo, UserInfos, UsersAdminControllerService, UsersGroup } from "@Gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@Gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { forkJoin, map, Observable, of } from "rxjs";

export interface DataSourceAccessRow {
    dataSource: GBaseObject;
    formGroup: FormGroup;
}
@Component({
    selector: "gebo-ai-deep-search-admin-component",
    templateUrl: "gebo-deep-search-admin.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIDeepSearchConfigAdminModule", multi: false },
        {
            provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIDeepSearchConfigAdminComponent), multi: true
        }]
})
export class GeboAIDeepSearchConfigAdminComponent extends BaseEntityEditingComponent<DeepSearchConfig> {
    protected override entityName: string = "DeepSearchConfig";
    protected minThreashold: number = 0.5;
    protected maxThreashold: number = 1.0;
    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl(),
        searchType: new FormControl(),
        userModified: new FormControl(),
        userCreated: new FormControl(),
        dateModified: new FormControl(),
        dateCreated: new FormControl(),
        consolidationPrompt: new FormControl(),
        analisysPrompt: new FormControl(),
        ragQueryOptions: new FormGroup({
            topK: new FormControl(),
            similarityThreashold: new FormControl(),
            completeness: new FormControl()
        }),
        firstHopSimilarityThreashold: new FormControl(),
        secondHopSimilarityThreashold: new FormControl(),
        graphRagTopN: new FormControl(),
        tokensLimit: new FormControl(),
        defaultConfig: new FormControl(),
        aclAliases: new FormControl(),
        aclInherited: new FormControl(),
        dataSourcesAccesses: new FormArray([]),
        perDataSourceConfigured: new FormControl(),
        externalSourceSearchEnabledByDefault: new FormControl(true)

    });
    protected defaultConfiguration?: DeepSearchConfig;
    protected searchType?: DeepSearchConfig.SearchTypeEnum = "MULTI_HOP";
    protected searchTypeOptions: { code: DeepSearchConfig.SearchTypeEnum, description: string }[] = [{ code: "MULTI_HOP", description: "Multi hop search" }, { code: "SINGLE_HOP", description: "Single semantic search" }];
    protected dataSources: GBaseObject[] = [];
    protected dsAccessRows: DataSourceAccessRow[] = [];
    constructor(injector: Injector,
        geboFormGroupsService: GeboFormGroupsService,
        confirmationService: ConfirmationService,
        geboUIActionRoutingService: GeboUIActionRoutingService,
        outputForwardingService: GeboUIOutputForwardingService,
        private deepSearchConfigService: GeboDeepSearchAdminControllerService,
        private usersService: UsersAdminControllerService) {
        super(injector, geboFormGroupsService, confirmationService, geboUIActionRoutingService, outputForwardingService);
        this.formGroup.controls["searchType"].valueChanges.subscribe({
            next: (value) => {
                this.searchType = value;
            }
        });
        this.formGroup.controls["perDataSourceConfigured"].valueChanges.subscribe({
            next: (value) => {
                this.toggleAccessModes(value === true);
            }
        });
    }
    override ngOnInit(): void {
        super.ngOnInit();
        this.loadingRelatedBackend = true;

        const ug: [Observable<GBaseObject[]>] = [this.deepSearchConfigService.getConfigurableDataSources()];
        forkJoin(ug).subscribe({
            next: (data) => {
                this.dataSources = data[0];
                this.buildDsAccessRows(this.formGroup.value.dataSourcesAccesses);
                this.toggleAccessModes(this.formGroup.controls["perDataSourceConfigured"].value === true);
            },
            complete: () => {
                this.loadingRelatedBackend = false;
            }
        });
    }
    protected getform(frm: string): FormGroup {
        return this.formGroup.controls[frm] as FormGroup;
    }
    protected override onLoadedPersistentData(actualValue: DeepSearchConfig): void {
        this.defaultExternalSourceSearch(actualValue);
        this.buildDsAccessRows(actualValue.dataSourcesAccesses);
        this.toggleAccessModes(actualValue.perDataSourceConfigured === true);
    }
    protected override onNewData(actualValue: DeepSearchConfig): void {
        this.defaultExternalSourceSearch(actualValue);
        this.buildDsAccessRows(actualValue.dataSourcesAccesses);
        this.toggleAccessModes(actualValue.perDataSourceConfigured === true);
    }
    override findByCode(code: string): Observable<DeepSearchConfig | null> {
        return this.deepSearchConfigService.getDeepSearchDefaultConfig();
    }

    /** A configuration saved before the flag existed has it unset, which means enabled. */
    private defaultExternalSourceSearch(actualValue: DeepSearchConfig) {
        if (actualValue?.externalSourceSearchEnabledByDefault === undefined
            || actualValue?.externalSourceSearchEnabledByDefault === null) {
            this.formGroup.controls["externalSourceSearchEnabledByDefault"].setValue(true);
        }
    }

    /** The grid of the sources is what counts when the access is set per data source, the list for every source otherwise. */
    public perDataSource: boolean = false;

    private toggleAccessModes(perDataSource: boolean) {
        this.perDataSource = perDataSource;
        const accessesArray = this.formGroup.controls['dataSourcesAccesses'] as FormArray;
        if (perDataSource) {
            accessesArray.enable();
        } else {
            accessesArray.disable();
        }
    }

    /** One row per configurable source, each with the ACL of its row of the grid (alias numbers). */
    protected buildDsAccessRows(incomingAccesses?: DeepSearchDataSourceAccess[]) {
        if (!this.dataSources || this.dataSources.length === 0) return;

        let currentAccesses: DeepSearchDataSourceAccess[] = incomingAccesses || this.formGroup.getRawValue().dataSourcesAccesses || [];

        let accessesArray = this.formGroup.controls['dataSourcesAccesses'] as FormArray;
        if (!accessesArray) {
            accessesArray = new FormArray<FormGroup>([]);
            this.formGroup.setControl('dataSourcesAccesses', accessesArray);
        }
        accessesArray.clear();

        this.dsAccessRows = this.dataSources.map(ds => {
            const access = currentAccesses.find(a => a.dataSourceId === ds.code);
            const group = new FormGroup({
                dataSourceId: new FormControl(ds.code),
                aclAliases: new FormControl(access?.aclAliases ? [...access.aclAliases] : [])
            });
            group.controls['aclAliases'].valueChanges.subscribe(() => this.formGroup.markAsDirty());
            accessesArray.push(group);
            const row: DataSourceAccessRow = { dataSource: ds, formGroup: group };
            return row;
        });
        if (!this.perDataSource) {
            accessesArray.disable();
        }
    }

    private prepareForSave(value: DeepSearchConfig): DeepSearchConfig {
        if (!value.perDataSourceConfigured) {
            value.dataSourcesAccesses = undefined;
        }
        return value;
    }

    override save(value: DeepSearchConfig): Observable<DeepSearchConfig> {
        return this.deepSearchConfigService.updateDeepSearchConfig(this.prepareForSave(value));
    }
    override insert(value: DeepSearchConfig): Observable<DeepSearchConfig> {
        return this.deepSearchConfigService.insertDeepSearchConfig(this.prepareForSave(value));
    }
    override delete(value: DeepSearchConfig): Observable<boolean> {
        return this.deepSearchConfigService.deleteDeepSearchConfig(value).pipe(map(val => true));
    }
    override canBeDeleted(value: DeepSearchConfig): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }

}