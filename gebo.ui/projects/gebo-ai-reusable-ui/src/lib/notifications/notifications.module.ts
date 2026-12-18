import { CommonModule } from "@angular/common";
import { ModuleWithProviders, NgModule } from "@angular/core";
import { GeboAIFieldTranslationContainerModule } from "../controls/field-translation-container/field-container.module";
import { MessageService } from "@openng/optimus-ui/api";
import { GeboAINotificationComponent } from "./notification.component";
import { GeboAIDisplayMessagesComponent } from "./display-messages.component";
import { ToastModule } from "@openng/optimus-ui/toast";
import { MessageModule } from "@openng/optimus-ui/message";
import { AccordionModule } from "@openng/optimus-ui/accordion";
import { ButtonModule } from "@openng/optimus-ui/button";
import { GeboAISystemMessagesComponent } from "./system-messages.component";
import { FormsModule } from "@angular/forms";
import { RadioButtonModule } from "@openng/optimus-ui/radiobutton";
import { GeboAINotificationsBellComponent } from "./notifications-bell.component";
import { GeboAINotificationPreferenceComponent } from "./notification-preference.component";

@NgModule({
  imports: [CommonModule,  GeboAIFieldTranslationContainerModule, ToastModule, MessageModule, ButtonModule, FormsModule, RadioButtonModule, AccordionModule],
  declarations: [GeboAINotificationComponent, GeboAIDisplayMessagesComponent, GeboAISystemMessagesComponent, GeboAINotificationsBellComponent, GeboAINotificationPreferenceComponent],
  exports: [GeboAINotificationComponent, GeboAIDisplayMessagesComponent, GeboAISystemMessagesComponent, GeboAINotificationsBellComponent, GeboAINotificationPreferenceComponent]
})
export class GeboAINotificationsModule {
  public static forRoot(): ModuleWithProviders<GeboAINotificationsModule> {
    return {
      ngModule: GeboAINotificationsModule,
      providers: [MessageService] 
    };
  }
}