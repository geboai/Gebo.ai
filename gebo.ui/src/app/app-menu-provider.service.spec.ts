/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { ConfigMonsterPipelineInfo, UserInfo } from '@Gebo.ai/gebo-ai-rest-api';
import { MegaMenuItem } from '@openng/optimus-ui/api';
import { EMPTY, NEVER, Observable, of } from 'rxjs';
import { AppMenuProviderService } from './app-menu-provider.service';

/**
 * The menu is built whatever the requests it reads answer: a request that fails, and
 * one that ends with nothing, as the interceptor of the platform ends a failed one.
 */
describe('AppMenuProviderService', () => {
  const admin: UserInfo = { username: 'admin@example.com', roles: ['ADMIN', 'USER'] } as UserInfo;
  const user: UserInfo = { username: 'user@example.com', roles: ['USER'] } as UserInfo;
  const setup: any = { groups: [], getSetupState: () => NEVER };
  const failing = <T>() => new Observable<T>(subscriber => subscriber.error(new Error('404')));
  const menuOf = (who: UserInfo, answers: { mcp?: Observable<boolean>, apiKeys?: Observable<boolean>, pipelines?: Observable<ConfigMonsterPipelineInfo[]> }): MegaMenuItem[] => {
    const service = new AppMenuProviderService(setup,
      { getUsersCanAccessMcpServersList: () => answers.mcp ?? of(true) } as any,
      { isUserGeneratedApiKeyGenerationAllowed: () => answers.apiKeys ?? of(true) } as any,
      { getConfigMonsterPipelines: () => answers.pipelines ?? of([]) } as any);
    let shown: MegaMenuItem[] = [];
    service.getMenuItems(who).subscribe(items => shown = items);
    return shown;
  };
  const ids = (items: MegaMenuItem[]) => items.map(item => item.id);

  it('builds the menu of an administrator with the assistants it read', () => {
    const items = ids(menuOf(admin, {}));
    expect(items).toContain('configMonsterMenuItem');
    expect(items).toContain('userIntegrationsMenuItem');
  });

  it('builds the menu of an administrator when the request of the assistants fails', () => {
    expect(ids(menuOf(admin, { pipelines: failing<ConfigMonsterPipelineInfo[]>() }))).toContain('adminMenuItem');
  });

  it('builds the menu of an administrator when the request of the assistants ends with nothing', () => {
    const items = ids(menuOf(admin, { pipelines: EMPTY }));
    expect(items).toContain('adminMenuItem');
    expect(items).toContain('configMonsterMenuItem');
  });

  it('builds the menu of a user, without the integrations, when a request of the integrations ends with nothing', () => {
    for (const answers of [{ mcp: EMPTY }, { apiKeys: EMPTY }, { mcp: failing<boolean>() }]) {
      const items = ids(menuOf(user, answers));
      expect(items).toContain('chatMenuItem');
      expect(items).not.toContain('userIntegrationsMenuItem');
      expect(items).not.toContain('adminMenuItem');
    }
  });
});
