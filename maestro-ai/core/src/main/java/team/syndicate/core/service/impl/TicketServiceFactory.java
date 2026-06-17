/*
 * Copyright 2026 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package team.syndicate.core.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.core.service.ITicketService;
import team.syndicate.core.service.ITicketServiceFactory;

/**
 * @author Serhii Akhmetshin
 * Created: 19/02/2025
 */
@Service
public class TicketServiceFactory implements ITicketServiceFactory {
    private final ITicketService ticketService;
    private final ITicketService asyncTicketService;

    @Autowired
    public TicketServiceFactory(ITicketService ticketService, ReceiveTicketAsyncHelper asyncHelper) {
        this.ticketService = ticketService;
        this.asyncTicketService = new TicketServiceAsyncAdapter(asyncHelper);
    }

    @Override
    public ITicketService sync() {
        return ticketService;
    }

    @Override
    public ITicketService async() {
        return asyncTicketService;
    }
}
