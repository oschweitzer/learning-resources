---
tags:
  - azure
  - az-900
  - d2-architecture-services
status: to-review
source: microsoft-learn
---

# Core architectural components of Azure

This lesson covers the two halves of Azure's architecture. The physical side is datacentres, regions, availability zones, region pairs and sovereign regions. The management side is resources, resource groups, subscriptions and management groups. Domain 2 is the heaviest part of the exam, and these terms come back in almost every other lesson, so learn the exact names and how each level relates to the next.

## Exam objectives covered

- Describe Azure regions, region pairs, and sovereign regions
- Describe availability zones
- Describe Azure datacenters
- Describe Azure resources and resource groups
- Describe subscriptions
- Describe management groups
- Describe the hierarchy of resource groups, subscriptions, and management groups

## Azure datacentres

Everything in Azure runs in datacentres. A datacentre is a building full of server racks with its own power, cooling and network equipment. It is the same idea as an on-premises server room, at a much larger scale.

You never pick a datacentre yourself. Microsoft groups datacentres into regions and availability zones, and those are the units you choose when you deploy something. If you want to see where Azure has infrastructure, Microsoft publishes an interactive map at https://infrastructuremap.microsoft.com/.

The physical layers from largest to smallest are geography, region, availability zone and datacentre.

## Regions

A region is a geographical area that contains at least one datacentre, and often several, linked by a low-latency network. When you create most resources, you pick the region they live in. Examples are West Europe, France Central and East US.

Two practical points matter for the exam.

- Not every service, VM size or storage type is available in every region. Region choice can therefore limit what you can deploy.
- Some services are global and don't ask for a region at all. The Learn module names Microsoft Entra ID, Azure Traffic Manager and Azure DNS as examples.

You choose a region for reasons like latency to your users, data residency rules and which services are available there.

## Availability zones

An availability zone is a group of one or more physically separate datacentres inside a region. Each zone has its own power, cooling and networking, so a failure in one zone leaves the others running. Microsoft describes a zone as a logical grouping, which means one zone can contain more than one datacentre.

Some facts from the current reliability documentation:

- Zones in a region are typically several kilometres apart and usually within 100 km of each other. That is far enough to limit shared local events and close enough for low latency.
- Microsoft aims for an inter-zone round-trip latency below roughly 2 milliseconds, which allows synchronous replication between zones.
- Every zone-enabled region has at least three zones. Most list three, and East US 2 lists four.
- Not every region has availability zones.
- Microsoft rolls out platform updates to one zone at a time in a region, so a multi-zone workload keeps running during updates.

One correction to the Learn module is worth knowing. The Learn unit warns that transferring data between zones could add cost. The current availability zones overview states that Azure doesn't charge for data transfer between zones in the same region, whether you use private or public IP addresses.

### How services use zones

Services support zones in different ways, and the exam likes these terms.

| Type | What it means | Who handles failover |
| --- | --- | --- |
| Zonal | You pin the resource to one zone that you choose. A VM in zone 1 is a typical example. | You. Deploy several zonal resources in different zones and handle replication and traffic yourself. |
| Zone-redundant | The service spreads or replicates the resource across several zones for you. Zone-redundant storage is an example. | Microsoft, automatically. |
| Nonzonal (regional) | The resource isn't configured for zones. Azure can place it in any zone. | Nobody. A zone outage can take it down. |

The Learn module also mentions non-regional services, which are always available from Azure geographies and survive both zone and region outages.

Zone numbers are not universal. Each subscription gets its own mapping from physical zones to logical zone numbers, so "zone 1" in one subscription might be a different physical zone from "zone 1" in another subscription.

Microsoft's guidance is that production workloads should use several availability zones when the region supports them. Zones don't protect against the loss of a whole region, so mission-critical workloads should be both multi-zone and multi-region.

## Region pairs

Microsoft associates some regions with a second region, usually in the same geography, to form a region pair. Examples from the current list include East US and West US, North Europe and West Europe, East Asia and Southeast Asia, and UK South and UK West.

Region pairs give three benefits when you use the pair as your secondary region:

- If a geography-wide outage happens, one region in every pair is prioritised for recovery.
- Azure staggers planned updates across the two regions of a pair, so a faulty update is less likely to hit both.
- Almost all pairs stay inside the same geography, which helps with data residency.

A small number of services use pairs directly. Geo-redundant storage (GRS), for example, replicates data to the paired region.

### What changed since the Learn module

The Learn unit still says that most regions are paired, that pairs are at least 483 km (300 miles) apart, and that services automatically fail over to the paired region during a disaster. The current region pairs page is more cautious, and you should follow it:

- Many regions have no pair. Newer regions such as Italy North, Poland Central, Spain Central, Austria East, Israel Central and Mexico Central are listed as nonpaired and rely on availability zones as their main redundancy.
- Deploying in a paired region doesn't by itself give you high availability, disaster recovery or automatic failover. You must design and test your own plan. Microsoft-managed failover of GRS storage only happens in catastrophic situations after repeated recovery attempts fail.
- You are not limited to your region's pair. You can use any region that meets your needs as a secondary.

The current page gives no minimum distance between paired regions.

### Asymmetric pairs

Most pairs are symmetric, meaning each region backs up the other. A few are one-way. Brazil South is paired with South Central US, which is outside Brazil, but South Central US is paired with North Central US, not Brazil South. West US 3 is paired one way with East US, while East US is paired both ways with West US.

## Sovereign regions

Sovereign regions are instances of Azure that are isolated from the main public cloud. Organisations use them for legal or compliance reasons.

| Sovereign cloud | Who it is for | Key points |
| --- | --- | --- |
| Azure Government | US federal, state and local government agencies and their partners, after an eligibility check | Physically isolated datacentres and networks in the US only. Access to systems that process customer data is limited to screened US persons. Regions include US Gov Arizona, US Gov Texas and US Gov Virginia, plus US DoD Central and US DoD East. |
| Microsoft Azure operated by 21Vianet (Azure in China) | Customers who need cloud services located in China | A physically separated instance located in China and operated independently by 21Vianet, not by Microsoft. It has a feature gap compared with global Azure. |

Azure Government offers IaaS, PaaS and SaaS on the same underlying technology as global Azure, but some features and services differ, so you check availability per service.

## Azure resources and resource groups

A resource is anything you create and manage in Azure. Virtual machines, storage accounts, web apps, databases and virtual networks are all resources. Azure Resource Manager (ARM), the deployment and management layer, also treats resource groups, subscriptions, management groups and tags as resources.

A resource group is a container for related resources. The rules to remember:

- Every resource must belong to exactly one resource group at a time.
- You can move many resources from one resource group to another, and you can add or remove resources at any time.
- Resource groups can't be nested inside other resource groups.
- The Learn module notes that you can't rename a resource group after creation, so pick a naming convention early.
- Deleting a resource group deletes every resource inside it.
- Access control (Azure RBAC), Azure Policy and resource locks can be applied at the resource group level, and they then apply to the resources inside.
- Tags applied to a resource group are not inherited by the resources inside it. This is a classic exam trap, because policies and role assignments are inherited but tags are not.

A resource group has a location. That location is where Azure stores the metadata about the resources in the group. The resources themselves can live in other regions, but Microsoft recommends keeping them in the same region as the group.

Microsoft's guidance is to group resources that share a lifecycle, so you deploy, update and delete them together. A temporary test environment in its own resource group is easy to clean up by deleting the group. A web app can still connect to a database in another resource group when the two have different lifecycles.

Resource groups also have limits. You can deploy up to 800 instances of a resource type in a resource group, although some resource types are exempt.

## Subscriptions

You need a subscription to use Azure. A subscription gives access to Azure services and is linked to an Azure account, which is an identity in Microsoft Entra ID or in a directory that Entra ID trusts. An account can hold one subscription or many.

A subscription is a unit of management, billing and scale. In practice it is two kinds of boundary:

- It is a billing boundary. Azure produces separate invoices and billing reports for each subscription.
- It is an access control boundary. You can apply access policies at subscription level, so a development subscription and a production subscription can have different people, rules and spending limits.

Subscriptions also carry quotas and limits. For example, the VM overview page gives a default of 20 total VM cores per region per subscription, which you can raise through a support request.

Common reasons to create extra subscriptions:

- You want to separate environments like sandbox, development, test and production.
- You want each team or project to have its own subscription so costs are easy to track.
- You want separate billing, for example production workloads on one invoice and dev/test on another.

## Management groups

Once you have many subscriptions, managing access and policy one subscription at a time becomes painful. Management groups sit above subscriptions and let you apply governance to many subscriptions at once. Anything you assign to a management group, like an Azure Policy or a role assignment, is inherited by every management group, subscription, resource group and resource below it.

Two typical uses from Microsoft's documentation:

- You assign a policy to a "Production" management group that limits VM creation to one region. Every subscription below inherits it, and subscription owners can't override it.
- You give a team access to several subscriptions with one Azure RBAC role assignment on their management group instead of scripting assignments per subscription.

Facts and limits to learn:

- A single directory (Microsoft Entra tenant) supports up to 10,000 management groups.
- A management group tree can be up to six levels deep. This count excludes the root level and the subscription level.
- Each management group and each subscription has only one parent. A management group can have many children.
- All subscriptions in a management group must trust the same Microsoft Entra tenant.
- Each directory has one root management group, shown by default as "Tenant root group". Its ID is the tenant ID. It can't be moved or deleted.
- New subscriptions land under the root management group by default.
- Nobody has access to the root management group by default. A Microsoft Entra Global Administrator can elevate their access and then assign roles to others.

## The management hierarchy

Azure has four levels of management scope: management groups, subscriptions, resource groups and resources. Settings applied at a higher level flow down to everything below. A policy on a subscription applies to all its resource groups and resources. A policy on one resource group applies only to that group's resources.

```mermaid
flowchart TD
    T["Microsoft Entra tenant"] --> R["Tenant root group (root management group)"]
    R --> MG1["Management group: Corp"]
    R --> MG2["Management group: Sandbox"]
    MG1 --> MG3["Management group: Production"]
    MG3 --> S1["Subscription: Prod-Web"]
    MG2 --> S2["Subscription: Dev-Test"]
    S1 --> RG1["Resource group: rg-web"]
    S1 --> RG2["Resource group: rg-data"]
    S2 --> RG3["Resource group: rg-lab"]
    RG1 --> X1["Resources: App Service, VNet"]
    RG2 --> X2["Resources: SQL Database"]
    RG3 --> X3["Resources: test VM"]
```

Read it from the bottom up when answering questions. A resource lives in one resource group. A resource group lives in one subscription. A subscription has one parent management group. Management groups nest up to six levels under the root.

## Coming from AWS

Microsoft's "Azure for AWS professionals" pages map the structure fairly directly.

| AWS | Azure | Note |
| --- | --- | --- |
| AWS account | Subscription | Both are billing, quota and resource boundaries. |
| Organizational unit (OU) | Management group | Governance assigned here cascades to child subscriptions. |
| Management account | Microsoft Entra tenant | Azure centralises administration at tenant level instead of a dedicated account. |
| Service control policies | Azure Policy plus Azure RBAC | Applied at management group, subscription, resource group or resource scope. |
| No direct equivalent | Resource group | In Azure every resource must sit in a resource group. |
| Region, Availability Zone | Region, availability zone | An Azure zone can contain more than one datacentre. |
| AZ ID | Physical zone mapped to a logical zone number per subscription | Zone numbers are not portable between subscriptions. |
| No equivalent | Region pair | Used by a few services for geo-replication. It isn't a disaster recovery plan by itself. |

## Exam tips

- If a question asks how to apply one policy or role assignment to many subscriptions at once, the answer is a management group.
- The exam often lists the hierarchy in the wrong order. The correct order from top to bottom is management groups, subscriptions, resource groups, resources.
- Deleting a resource group deletes everything in it, which is why one resource group per short-lived project is a common pattern.
- Policies and role assignments inherit down the hierarchy, but tags on a resource group don't flow down to its resources.
- A zone-redundant service fails over automatically, while zonal resources need you to deploy copies in other zones yourself.
- Availability zones protect against a datacentre or zone failure inside one region. They don't protect against a whole-region outage, which needs a second region.
- Older practice questions may say region pairs fail over automatically. Current Microsoft documentation says pairing alone gives no automatic failover, and many newer regions have no pair at all.
- Azure Government and Azure operated by 21Vianet are separate sovereign instances, not just regions you can pick from a normal subscription.

## Check yourself

1. Your company has 40 subscriptions across three departments. Security wants every subscription in the Finance department to allow VMs only in West Europe, and new Finance subscriptions should get the rule automatically. What should you use?
   <details><summary>Answer</summary>Place the Finance subscriptions under a Finance management group and assign an Azure Policy at that management group. Every subscription below inherits it, including ones added later.</details>
2. A developer deletes a resource group called rg-demo. It contains a VM, a disk, a virtual network and a public IP address. What happens to those resources?
   <details><summary>Answer</summary>All of them are deleted. Deleting a resource group deletes every resource in it.</details>
3. You deploy one VM in availability zone 1 of France Central. Is this VM protected if zone 1 fails?
   <details><summary>Answer</summary>No. It is a zonal resource. To survive a zone failure you need more VMs in other zones (for example zones 2 and 3) and you handle traffic routing and replication yourself.</details>
4. A team says their app is safe from a regional disaster because they deployed it in North Europe, which is paired with West Europe. Is that correct?
   <details><summary>Answer</summary>No. Deploying in a paired region doesn't by itself give high availability, disaster recovery or automatic failover. They need to deploy and replicate to a second region and plan the failover themselves.</details>
5. A US federal agency needs Azure services in datacentres located only in the US and operated by screened US persons. What should it use?
   <details><summary>Answer</summary>Azure Government, a sovereign cloud with physically isolated datacentres and networks in the US. Eligibility is validated before access.</details>
6. What is the maximum depth of a management group tree, and what does that count exclude?
   <details><summary>Answer</summary>Six levels, not counting the root management group level or the subscription level.</details>
7. You put a "CostCentre=Marketing" tag on a resource group. Will the VMs inside show this tag in cost reports?
   <details><summary>Answer</summary>No. Resources don't inherit tags from their resource group. You need to tag the resources themselves.</details>
8. Your organisation wants separate invoices for production and for dev/test, and different people with access to each. What is the simplest structure?
   <details><summary>Answer</summary>Two subscriptions. A subscription is both a billing boundary (separate invoice) and an access control boundary.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-core-architectural-components-of-azure/
- https://learn.microsoft.com/training/modules/describe-core-architectural-components-of-azure/2-what-microsoft-azure
- https://learn.microsoft.com/training/modules/describe-core-architectural-components-of-azure/3-get-started-azure-accounts
- https://learn.microsoft.com/training/modules/describe-core-architectural-components-of-azure/5-describe-azure-physical-infrastructure
- https://learn.microsoft.com/training/modules/describe-core-architectural-components-of-azure/6-describe-azure-management-infrastructure
- https://learn.microsoft.com/training/modules/describe-core-architectural-components-of-azure/9-summary
- https://learn.microsoft.com/azure/reliability/availability-zones-overview
- https://learn.microsoft.com/azure/reliability/regions-paired
- https://learn.microsoft.com/azure/azure-government/documentation-government-welcome
- https://learn.microsoft.com/azure/china/overview-operations
- https://learn.microsoft.com/azure/private-link/private-link-overview
- https://learn.microsoft.com/azure/azure-resource-manager/management/overview
- https://learn.microsoft.com/azure/governance/management-groups/overview
- https://learn.microsoft.com/azure/virtual-machines/overview
- https://learn.microsoft.com/azure/architecture/aws-professional/accounts
- https://learn.microsoft.com/azure/architecture/aws-professional/regions-zones
