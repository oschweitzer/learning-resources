---
tags:
  - azure
  - az-900
status: to-review
source: microsoft-learn
---

# AZ-900 study plan

This plan follows the official study guide, version "skills measured as of July 20, 2026". Every objective below is copied from that list, so if a topic is not here, it is not on the exam outline.

You already know AWS well, and that changes the balance. Domain 1 (cloud concepts) is mostly the same material as AWS Cloud Practitioner, so it gets three short sessions. The time goes to Azure names and to the management and governance domain, where AWS habits can mislead you.

## The exam at a glance

| Item | Detail |
| --- | --- |
| Exam | AZ-900 Microsoft Azure Fundamentals |
| Passing score | 700 out of 1,000 |
| Question style | "Describe" level. You recognise services and pick the right one for a scenario. You never configure anything. |
| Expiry | Fundamentals certifications do not expire |
| Free practice | Practice assessment on AI Skills Navigator: http://aka.ms/AZ900-PA |
| Exam interface demo | https://aka.ms/examdemo |

Duration and price are on the exam page and depend on your country, so check them when you book.

| Domain | Weight | Sessions | Anki domain tag |
| --- | --- | --- | --- |
| 1. Describe cloud concepts | 25–30% | 1 to 2 | `d1-cloud-concepts` |
| 2. Describe Azure architecture and services | 35–40% | 3 to 10 | `d2-architecture-services` |
| 3. Describe Azure management and governance | 30–35% | 11 to 13 | `d3-management-governance` |

## How to use this plan

The plan has 15 sessions of 60 to 90 minutes, five per week over three weeks. If you want to go faster, do two sessions a day and finish in about ten days.

Each session follows the same loop. Read the matching lesson of the [course](course/README.md) (or the Microsoft Learn module), tick the objectives you can explain out loud without notes, then study the Anki cards for that section the same day. The hands-on part is optional but it makes resource groups, locks and policies stick much better than reading.

For Anki, import the whole deck once (see [`anki/README.md`](anki/README.md)). Then, each session, build a filtered deck for the section you just covered: *Tools > Create Filtered Deck*, search `deck:Azure::AZ-900 tag:storage is:new` (swap `storage` for the session's tag), and study it. After that, normal reviews take over.

Use the free practice assessment three times: once as a baseline in session 1, once at the midpoint in session 10, and on the last two sessions. My rule of thumb (not an official threshold) is to book the exam once you score 80% or more twice in a row.

For hands-on work, the Azure free account gives you credit for up to 30 days. Set a budget alert before anything else, put every lab in its own resource group, and delete that group at the end of the session.

## Week 1: cloud concepts and core architecture

### Session 1: cloud computing

Module: [Describe cloud computing](https://learn.microsoft.com/training/modules/describe-cloud-compute/). Anki tag `cloud-computing`.

- [ ] Define cloud computing
- [ ] Describe the shared responsibility model
- [ ] Define cloud models, including public, private, and hybrid
- [ ] Identify appropriate use cases for each cloud model
- [ ] Describe the consumption-based model
- [ ] Compare cloud pricing models
- [ ] Describe serverless

Most of this is familiar from AWS. Learn Microsoft's exact wording: the customer always owns information and data, and accounts and identities, whatever the service type. Devices are the customer's in IaaS and PaaS, and shared in SaaS in the current docs. Pricing models on Azure are pay-as-you-go, reservations, the savings plan for compute and Spot VMs.

Before reading anything, take the practice assessment once to get a baseline. Don't worry about the score.

### Session 2: benefits of the cloud and service types

Modules: [Describe the benefits of using cloud services](https://learn.microsoft.com/training/modules/describe-benefits-use-cloud-services/) and [Describe cloud service types](https://learn.microsoft.com/training/modules/describe-cloud-service-types/). Anki tags `cloud-benefits` and `service-types`.

- [ ] Describe the benefits of high availability and scalability in the cloud
- [ ] Describe the benefits of reliability and predictability in the cloud
- [ ] Describe the benefits of security and governance in the cloud
- [ ] Describe the benefits of manageability in the cloud
- [ ] Describe infrastructure as a service (IaaS)
- [ ] Describe platform as a service (PaaS)
- [ ] Describe software as a service (SaaS)
- [ ] Identify appropriate use cases for each cloud service type (IaaS, PaaS, and SaaS)

Learn the SLA arithmetic (99.9% is about 43 minutes of downtime a month, 99.99% about 4 minutes). Also learn the difference between management "of" the cloud and management "in" the cloud. Both come up in questions.

### Session 3: regions, zones and datacentres

Module: [Describe the core architectural components of Azure](https://learn.microsoft.com/training/modules/describe-core-architectural-components-of-azure/), first half. Anki tag `core-architecture`.

- [ ] Describe Azure regions, region pairs, and sovereign regions
- [ ] Describe availability zones
- [ ] Describe Azure datacenters

Region pairs and sovereign regions have no AWS equivalent, so spend your time there. Know the three benefits of a pair and the two sovereign examples (Azure Government and Azure operated by 21Vianet in China).

### Session 4: resources, resource groups, subscriptions and management groups

Same module, second half. Anki tag `core-architecture`.

- [ ] Describe Azure resources and resource groups
- [ ] Describe subscriptions
- [ ] Describe management groups
- [ ] Describe the hierarchy of resource groups, subscriptions, and management groups

This is the part that differs most from AWS. Draw the hierarchy from memory: management groups, subscriptions, resource groups, resources. Then answer these out loud: can resource groups nest? Can a resource sit in two groups? What happens when you delete a group?

Hands-on: create a resource group, create a storage account inside it, add a tag, then delete the resource group and watch the storage account disappear with it.

### Session 5: week 1 review

- [ ] Clear the Anki backlog for `d1-cloud-concepts` and `core-architecture`
- [ ] Take the knowledge check at the end of each module from sessions 1 to 4
- [ ] Re-read the units where you got a knowledge check question wrong

## Week 2: compute, networking, storage, identity and security

### Session 6: compute and application hosting

Module: [Describe Azure compute services](https://learn.microsoft.com/training/modules/describe-azure-compute-networking-services/). Anki tag `compute-networking`.

- [ ] Compare compute types, including containers, virtual machines, and functions
- [ ] Describe virtual machine options, including Azure virtual machines, Azure Virtual Machine Scale Sets, availability sets, and Azure Virtual Desktop
- [ ] Describe the resources required for virtual machines
- [ ] Describe application hosting options, including web apps, containers, and virtual machines

Availability sets are the new concept here. They spread VMs over fault domains and update domains inside one datacentre, which protects against rack failures and maintenance, not against losing a whole zone.

Hands-on: start the "Create a virtual machine" wizard in the portal without deploying. Note every resource it plans to create (disk, NIC, VNet, public IP, NSG).

### Session 7: networking

Module: [Describe Azure networking services](https://learn.microsoft.com/training/modules/describe-azure-networking-services/). Anki tag `compute-networking`.

- [ ] Describe virtual networking, including the purpose of Azure virtual networks, subnets, peering, Azure DNS, Azure VPN Gateway, and ExpressRoute
- [ ] Define public and private endpoints

Map each service to its AWS cousin (VPC, peering, Route 53 hosted zones, Site-to-Site VPN, Direct Connect, PrivateLink), then learn what differs. Azure DNS cannot sell you a domain name. VPN Gateway types are site-to-site, point-to-site and network-to-network. ExpressRoute has four connectivity models.

### Session 8: storage

Module: [Describe Azure storage services](https://learn.microsoft.com/training/modules/describe-azure-storage-services/). Anki tag `storage`.

- [ ] Compare Azure Storage services
- [ ] Describe storage tiers
- [ ] Describe redundancy options
- [ ] Describe storage account options and storage types
- [ ] Identify options for moving files, including AzCopy, Azure Storage Explorer, and Azure File Sync
- [ ] Describe migration options, including Azure Migrate and Azure Data Box

This is a heavy session. Learn the redundancy table by heart (LRS, ZRS, GRS, GZRS and the RA- variants), the minimum days per tier (30, 90, 180) and when to pick each file-moving tool.

Hands-on: create a storage account, upload a file to a container, change its tier to cool, then open the same account in Azure Storage Explorer.

### Session 9: identity and access

Module: [Describe Azure identity, access, and security](https://learn.microsoft.com/training/modules/describe-azure-identity-access-security/), identity units. Anki tag `identity-security`.

- [ ] Describe directory services in Azure, including Microsoft Entra ID and Microsoft Entra Domain Services
- [ ] Describe authentication methods in Azure, including single sign-on (SSO), multifactor authentication (MFA), and passwordless
- [ ] Describe external identities in Azure
- [ ] Describe Microsoft Entra Conditional Access
- [ ] Describe Azure role-based access control (RBAC)

The trap is that RBAC grants roles at a scope and inherits downwards. There is no JSON policy document like on AWS IAM. Know the four basic built-in roles (Owner, Contributor, Reader, User Access Administrator).

### Session 10: security, then midpoint check

Same module, security units. Anki tag `identity-security`.

- [ ] Describe the concept of Zero Trust
- [ ] Describe the purpose of the defense-in-depth model
- [ ] Describe the purpose of Microsoft Defender for Cloud

Learn the seven defence-in-depth layers in order and the three Zero Trust principles. Then take the practice assessment a second time and write down every objective behind a wrong answer.

## Week 3: management and governance, then exam prep

### Session 11: cost management

Module: [Describe cost management in Azure](https://learn.microsoft.com/training/modules/describe-cost-management-azure/). Anki tag `cost`.

- [ ] Describe factors that can affect costs in Azure
- [ ] Explore the pricing calculator
- [ ] Describe cost management capabilities in Azure
- [ ] Describe the purpose of tags

Hands-on: in the pricing calculator, estimate a small VM plus a storage account in two different regions and compare the totals. Then create a budget with an alert in Cost Management.

### Session 12: governance and compliance

Module: [Describe features and tools in Azure for governance and compliance](https://learn.microsoft.com/training/modules/describe-features-tools-azure-for-governance-compliance/). Anki tag `governance`.

- [ ] Describe the purpose of Microsoft Purview in Azure
- [ ] Describe the purpose of Azure Policy
- [ ] Describe the purpose of resource locks

Hands-on: put a Delete lock on a resource group and try to delete it. Then assign the built-in "Allowed locations" policy to the group and try to create a resource in a region that isn't allowed. Remove both and delete the group afterwards.

### Session 13: management tools and monitoring

Modules: [Describe features and tools for managing and deploying Azure resources](https://learn.microsoft.com/training/modules/describe-features-tools-manage-deploy-azure-resources/) and [Describe monitoring tools in Azure](https://learn.microsoft.com/training/modules/describe-monitoring-tools-azure/). Anki tags `management-tools` and `monitoring`.

- [ ] Describe the Azure portal
- [ ] Describe Azure Cloud Shell, Azure CLI, and Azure PowerShell
- [ ] Describe the purpose of Azure Arc
- [ ] Describe infrastructure as code (IaC)
- [ ] Describe Azure Resource Manager (ARM) and ARM templates
- [ ] Describe the purpose of Azure Advisor
- [ ] Describe Azure Service Health
- [ ] Describe Azure Monitor, including Log Analytics, Azure Monitor alerts, and Azure Monitor Application Insights

Hands-on: open Cloud Shell and run `az group list -o table`. Then open Advisor and Service Health in the portal and look at what they show for your subscription.

### Session 14: full practice run

- [ ] Take the practice assessment in one go, timed, without notes
- [ ] For every wrong answer, find the matching objective in this plan and re-read that unit
- [ ] Clear the Anki backlog

### Session 15: final review

- [ ] Go through every unticked objective above
- [ ] Re-read the traps list below
- [ ] Try the exam sandbox to get used to the interface
- [ ] Take the practice assessment one last time and book the exam if you're at 80% or more

## Traps for someone coming from AWS

- Questions are about recognising and choosing, at the "describe" level. You never write a CLI command or a template.
- Region pairs and sovereign regions have no AWS equivalent, and the exam likes them.
- An availability set protects against failures inside one datacentre. An availability zone protects against losing a datacentre.
- Every resource must be in one resource group, groups do not nest, and deleting a group deletes its contents.
- Azure DNS hosts domains but cannot register (sell) them.
- RBAC controls what people can do. Azure Policy controls what resources may look like. Resource locks block changes for everyone, Owners included, until the lock is removed.
- Tags are not inherited from the resource group by default.
- The archive tier is offline. A blob must be rehydrated before it can be read, which takes hours.
- Service Health has three layers: Azure status (everyone), Service Health (your services and regions), Resource Health (your individual resources).
- Entra ID was called Azure Active Directory until 2023. Older courses and question banks still use the old name.

## Not in the current skills list

Older courses and question banks often cover the TCO calculator, Azure Blueprints and the Service Trust Portal. None of them is in the July 2026 skills list, so don't spend time on them. If a third-party question bank drills them heavily, it is probably out of date.

## Sources

- Study guide for Exam AZ-900: https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- Microsoft Certified: Azure Fundamentals: https://learn.microsoft.com/en-us/credentials/certifications/azure-fundamentals/
- Learning path, part 1, Describe cloud concepts: https://learn.microsoft.com/en-us/training/paths/microsoft-azure-fundamentals-describe-cloud-concepts/
- Learning path, part 2, Describe Azure architecture and services: https://learn.microsoft.com/en-us/training/paths/azure-fundamentals-describe-azure-architecture-services/
- Learning path, part 3, Describe Azure management and governance: https://learn.microsoft.com/en-us/training/paths/describe-azure-management-governance/
