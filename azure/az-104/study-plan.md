---
tags:
  - azure
  - az-104
status: to-review
source: microsoft-learn
---

# AZ-104 study plan

This plan follows the official study guide, version "skills measured as of April 17, 2026". Every objective below is copied word for word from that list.

AZ-104 is a different animal from AZ-900. Questions ask how to configure things, which setting to change and in what order, so reading alone won't get you through. The plan pairs almost every session with one of Microsoft's official labs. Your AWS experience helps with the concepts (VPC, IAM, S3, EBS, ELB, CloudWatch) but not with the Azure portal blades, CLI commands and option names the exam asks about.

## The exam at a glance

| Item | Detail |
| --- | --- |
| Exam | AZ-104 Microsoft Azure Administrator |
| Certification | Microsoft Certified: Azure Administrator Associate |
| Passing score | 700 out of 1,000 |
| Renewal | Every year, through a free online assessment on Microsoft Learn |
| Microsoft Learn during the exam | Allowed on associate exams (learn.microsoft.com only, the timer keeps running) |
| Free practice | Practice assessment on AI Skills Navigator: http://aka.ms/AZ104-PA |
| Exam interface demo | https://aka.ms/examdemo, which shows every question format |

Duration and price are on the exam page and depend on your country, so check them when you book.

| Domain | Weight | Sessions | Anki domain tag |
| --- | --- | --- | --- |
| 1. Manage Azure identities and governance | 20–25% | 2 to 5 | `d1-identity-governance` |
| 2. Implement and manage storage | 15–20% | 6 to 9 | `d2-storage` |
| 3. Deploy and manage Azure compute resources | 20–25% | 11 to 16 | `d3-compute` |
| 4. Implement and manage virtual networking | 15–20% | 17 to 22 | `d4-networking` |
| 5. Monitor and maintain Azure resources | 10–15% | 23 to 26 | `d5-monitor-backup` |

## How to use this plan

The plan has 30 sessions of about 90 minutes, five per week over six weeks. Labs make sessions longer, so plan two hours when a lab is listed.

Each session follows the same loop. Read the Microsoft Learn module, do the lab, tick the objectives you could do again without the instructions, then study the Anki cards for the section the same day. For Anki, import the whole deck once (see [`anki/README.md`](anki/README.md)), then build a filtered deck per session: *Tools > Create Filtered Deck*, search `deck:Azure::AZ-104 tag:storage-access is:new`, replacing the tag with the session's tag.

Use the free practice assessment four times: in session 1 as a baseline, in session 15 at the midpoint, and in sessions 27 and 30. My rule of thumb (not an official threshold) is to book the exam once you score 80% or more twice in a row.

Microsoft Learn is open during the exam, but the timer keeps running. Use it for one or two lookups (a CLI parameter, a SKU feature), not to learn a topic during the test. Practise finding pages quickly during your revision sessions.

### Labs and cost

The labs come from Microsoft's official AZ-104 course and are free to read: https://microsoftlearning.github.io/AZ-104-MicrosoftAzureAdministrator/. They are written for instructor-led classes, so a few steps assume a lab tenant, and you'll adapt them to your own subscription.

Running them costs money. Bastion, VPN gateways, Application Gateway, load balancers and Site Recovery are billed by the hour even when idle. To keep the bill small:

- Set a budget with an alert before your first lab.
- Put each lab in its own resource group and delete the group at the end of the session.
- Use the smallest VM sizes, and deallocate VMs (not just shut them down from the OS) between sessions.
- Labs 01 and 02a change Microsoft Entra ID settings. Do them in a personal or test tenant, never in your employer's tenant.

## Week 1: identities and governance

### Session 1: baseline and tooling

Learning path: [AZ-104: Prerequisites for Azure administrators](https://learn.microsoft.com/en-us/training/paths/az-104-administrator-prerequisites/). Anki tag `tooling`.

There is no exam objective here, but every later lab assumes you can use the portal, Cloud Shell, Azure CLI and Azure PowerShell. Skim the modules you already know from AZ-900 and focus on the CLI and PowerShell syntax (`az group create` vs `New-AzResourceGroup`).

- [ ] Take the practice assessment once as a baseline, without studying first
- [ ] Open Cloud Shell, create its storage for persistence, and run `az account show` and `Get-AzContext`

### Session 2: Microsoft Entra users and groups

Module: [Understand Microsoft Entra ID](https://learn.microsoft.com/training/modules/understand-azure-active-directory/) and [Create, configure, and manage identities](https://learn.microsoft.com/training/modules/create-configure-manage-identities/). Lab 01: Manage Microsoft Entra ID Identities. Anki tag `entra-users-groups`.

- [ ] Create users and groups
- [ ] Manage user and group properties
- [ ] Manage licenses in Microsoft Entra ID
- [ ] Manage external users
- [ ] Configure self-service password reset (SSPR)

Classic exam details: a licence can't be assigned until the user has a usage location, dynamic groups need Entra ID P1, and deleted users can be restored for 30 days.

### Session 3: Azure RBAC

Module: [Secure your Azure resources with Azure RBAC](https://learn.microsoft.com/training/modules/secure-azure-resources-with-rbac/). Lab 02a: Manage Subscriptions and RBAC. Anki tag `rbac`.

- [ ] Manage built-in Azure roles
- [ ] Assign roles at different scopes
- [ ] Interpret access assignments

This is where AWS habits mislead you. There are no policy documents attached to users. A role definition (Actions, NotActions, DataActions, NotDataActions) is assigned to a principal at a scope, and it is inherited downwards. Learn to read a custom role JSON and say what it allows, because the exam shows them.

### Session 4: subscriptions, management groups, resource groups, tags and locks

Module: [Describe the core architectural components of Azure](https://learn.microsoft.com/training/modules/describe-core-architectural-components-of-azure/) as a refresher, plus the docs on [resource locks](https://learn.microsoft.com/azure/azure-resource-manager/management/lock-resources) and [moving resources](https://learn.microsoft.com/azure/azure-resource-manager/management/move-resource-group-and-subscription). Lab 02a (management groups part). Anki tag `governance`.

- [ ] Configure resource locks
- [ ] Apply and manage tags on resources
- [ ] Manage resource groups
- [ ] Manage subscriptions
- [ ] Configure management groups

### Session 5: Azure Policy and cost control

Module: [Azure Policy initiatives](https://learn.microsoft.com/training/modules/sovereignty-policy-initiatives/). Lab 02b: Manage Governance via Azure Policy. Anki tags `governance` and `cost`.

- [ ] Implement and manage Azure Policy
- [ ] Manage costs by using alerts, budgets, and Azure Advisor recommendations

Learn the policy effects (Deny, Audit, Append, Modify, DeployIfNotExists, AuditIfNotExists, Disabled) and which ones need a managed identity to remediate. Create a budget with an alert at 80% of a small amount.

## Week 2: storage

### Session 6: storage accounts

Module: [Configure storage accounts](https://learn.microsoft.com/training/modules/configure-storage-accounts/). Anki tag `storage-accounts`.

- [ ] Create and configure storage accounts
- [ ] Configure Azure Storage redundancy
- [ ] Configure storage account encryption

Know which account type supports which redundancy (premium accounts never offer geo-redundancy) and what needs to be decided at creation time (infrastructure encryption, for example).

### Session 7: securing storage access

Module: [Configure Azure Storage security](https://learn.microsoft.com/training/modules/configure-storage-security/). Anki tag `storage-access`.

- [ ] Configure Azure Storage firewalls and virtual networks
- [ ] Create and use shared access signature (SAS) tokens
- [ ] Configure stored access policies
- [ ] Manage access keys

This session is worth extra time because the exam loves SAS. Know the three SAS types, how a stored access policy lets you revoke a service SAS, and what rotating an account key breaks.

### Session 8: Blob Storage

Module: [Configure Azure Blob Storage](https://learn.microsoft.com/training/modules/configure-blob-storage/). Anki tag `blob`.

- [ ] Create and configure a container in Azure Blob Storage
- [ ] Configure storage tiers
- [ ] Configure soft delete for blobs and containers
- [ ] Configure blob lifecycle management
- [ ] Configure blob versioning
- [ ] Configure object replication

Write a lifecycle policy JSON by hand at least once (move to cool after 30 days, archive after 90, delete after 365). Object replication needs versioning on both accounts and change feed on the source.

### Session 9: Azure Files and data tools

Module: [Configure Azure Files](https://learn.microsoft.com/training/modules/configure-azure-files-file-sync/). Lab 07: Manage Azure storage. Anki tag `files`.

- [ ] Create and configure a file share in Azure Files
- [ ] Configure snapshots and soft delete for Azure Files
- [ ] Configure identity-based access for Azure Files
- [ ] Manage data by using Azure Storage Explorer and AzCopy

Mount a share from your own machine. If it fails, check whether your network blocks outbound port 445, which is a classic exam scenario.

### Session 10: review of weeks 1 and 2

- [ ] Clear the Anki backlog for `d1-identity-governance` and `d2-storage`
- [ ] Take the knowledge check of every module so far
- [ ] Redo the steps of Lab 07 from memory with Azure CLI instead of the portal

## Week 3: compute, part 1

### Session 11: ARM templates and Bicep

Module: [Deploy Azure infrastructure by using JSON ARM templates](https://learn.microsoft.com/training/modules/create-azure-resource-manager-template-vs-code/) and the [Bicep overview](https://learn.microsoft.com/azure/azure-resource-manager/bicep/overview). Lab 03: Manage Azure resources by using Azure Resource Manager Templates. Anki tag `arm-bicep`.

- [ ] Interpret an Azure Resource Manager template or a Bicep file
- [ ] Modify an existing Azure Resource Manager template
- [ ] Modify an existing Bicep file
- [ ] Deploy resources by using an Azure Resource Manager template or a Bicep file
- [ ] Export a deployment as an Azure Resource Manager template or convert an Azure Resource Manager template to a Bicep file

Exam questions show a template and ask what it deploys or which line to change. Practise reading parameters, variables, `dependsOn`, `copy` loops and outputs in both JSON and Bicep.

### Session 12: creating VMs, sizes and disks

Module: [Introduction to Azure virtual machines](https://learn.microsoft.com/training/modules/intro-to-azure-virtual-machines/). Anki tag `vm`.

- [ ] Create a virtual machine
- [ ] Manage virtual machine sizes
- [ ] Manage virtual machine disks
- [ ] Configure encryption at host for Azure virtual machines

### Session 13: VM availability and scale sets

Module: [Configure virtual machine availability](https://learn.microsoft.com/training/modules/configure-virtual-machine-availability/). Lab 08: Manage Virtual Machines. Anki tag `vm-availability`.

- [ ] Deploy virtual machines to availability zones and availability sets
- [ ] Deploy and configure an Azure Virtual Machine Scale Sets

Know the SLAs (99.9% single VM with premium storage, 99.95% availability set, 99.99% across zones) and the fact that a VM can only join an availability set when it is created.

### Session 14: moving VMs and week 3 review

Docs: [Move resources to a new resource group or subscription](https://learn.microsoft.com/azure/azure-resource-manager/management/move-resource-group-and-subscription) and [Azure Resource Mover](https://learn.microsoft.com/azure/resource-mover/overview). Anki tag `vm`.

- [ ] Move a virtual machine to another resource group, subscription, or region
- [ ] Clear the Anki backlog for sessions 11 to 13

### Session 15: App Service, then midpoint check

Modules: [Configure Azure App Service plans](https://learn.microsoft.com/training/modules/configure-app-service-plans/) and [Configure Azure App Service](https://learn.microsoft.com/training/modules/configure-azure-app-services/). Lab 09a: Implement Web Apps. Anki tag `app-service`.

- [ ] Provision an App Service plan
- [ ] Configure scaling for an App Service plan
- [ ] Create an App Service
- [ ] Configure certificates and Transport Layer Security (TLS) for an App Service
- [ ] Map an existing custom DNS name to an App Service
- [ ] Configure backup for an App Service
- [ ] Configure networking settings for an App Service
- [ ] Configure deployment slots for an App Service

Learn which features need which plan tier: custom domains from Shared, backups from Basic, deployment slots and autoscale from Standard. Then take the practice assessment a second time and list every objective behind a wrong answer.

## Week 4: containers and networking, part 1

### Session 16: containers

Module: [Configure Azure Container Instances](https://learn.microsoft.com/training/modules/configure-azure-container-instances/) and the docs on [Azure Container Registry](https://learn.microsoft.com/azure/container-registry/container-registry-intro) and [Azure Container Apps](https://learn.microsoft.com/azure/container-apps/overview). Labs 09b (Container Instances) and 09c (Container Apps). Anki tag `containers`.

- [ ] Create and manage an Azure Container Registry
- [ ] Provision a container by using Azure Container Instances
- [ ] Provision a container by using Azure Container Apps
- [ ] Manage sizing and scaling for containers, including Azure Container Instances and Azure Container Apps

### Session 17: virtual networks, subnets and public IPs

Module: [Configure virtual networks](https://learn.microsoft.com/training/modules/configure-virtual-networks/). Lab 04: Implement Virtual Networking. Anki tag `vnet`.

- [ ] Create and configure virtual networks and subnets
- [ ] Configure public IP addresses

Remember that Azure reserves five addresses in every subnet. Questions that ask "how many VMs fit in this /28" rely on it.

### Session 18: peering and routing

Modules: [Configure Azure Virtual Network peering](https://learn.microsoft.com/training/modules/configure-vnet-peering/) and [Manage and control traffic flow with routes](https://learn.microsoft.com/training/modules/control-network-traffic-flow-with-routes/). Lab 05: Implement Intersite Connectivity. Anki tag `peering-routing`.

- [ ] Create and configure virtual network peering
- [ ] Configure user-defined routes

### Session 19: NSGs, ASGs and Bastion

Module: [Configure network security groups](https://learn.microsoft.com/training/modules/configure-network-security-groups/) and the [Azure Bastion](https://learn.microsoft.com/azure/bastion/bastion-overview) docs. Anki tag `nsg-bastion`.

- [ ] Create and configure network security groups (NSGs) and application security groups
- [ ] Evaluate effective security rules in NSGs
- [ ] Implement Azure Bastion

Practise evaluating rules by hand: subnet NSG then NIC NSG for inbound traffic, NIC then subnet for outbound, lowest priority number wins. Deploy Bastion with the Developer SKU, which is free, to avoid hourly charges.

### Session 20: service endpoints, private endpoints and Azure DNS

Module: [Host your domain on Azure DNS](https://learn.microsoft.com/training/modules/host-domain-azure-dns/) and the docs on [service endpoints](https://learn.microsoft.com/azure/virtual-network/virtual-network-service-endpoints-overview) and [private endpoints](https://learn.microsoft.com/azure/private-link/private-endpoint-overview). Anki tags `endpoints` and `dns`.

- [ ] Configure service endpoints for Azure platform as a service (PaaS)
- [ ] Configure private endpoints for Azure PaaS
- [ ] Configure Azure DNS

Be clear about the difference. A service endpoint keeps the PaaS public endpoint but lets you lock it to a subnet. A private endpoint gives the resource a private IP and needs a private DNS zone to resolve.

## Week 5: networking, part 2, and monitoring

### Session 21: load balancing

Modules: [Introduction to Azure Load Balancer](https://learn.microsoft.com/training/modules/intro-to-azure-load-balancer/) and [Introduction to Azure Application Gateway](https://learn.microsoft.com/training/modules/intro-to-azure-application-gateway/). Lab 06: Implement Network Traffic Management. Anki tag `load-balancing`.

- [ ] Configure an internal or public load balancer
- [ ] Troubleshoot load balancing

Most "troubleshoot load balancing" questions come down to three things: a failing health probe, an NSG blocking the probe or the traffic, or a backend that isn't listening on the port.

### Session 22: network troubleshooting

Module: [Introduction to Azure Network Watcher](https://learn.microsoft.com/training/modules/intro-to-azure-network-watcher/). Anki tag `network-watcher`.

- [ ] Troubleshoot network connectivity
- [ ] Use Azure Network Watcher and Connection monitor

Map each tool to the question it answers. IP flow verify tells you which NSG rule allows or denies a packet. Next hop tells you where routing sends it. Connection troubleshoot tests a path end to end, and Connection monitor watches it over time.

### Session 23: Azure Monitor metrics and logs

Module: [Monitor your Azure virtual machines with Azure Monitor](https://learn.microsoft.com/training/modules/monitor-azure-vm-using-diagnostic-data/). Anki tag `monitor`.

- [ ] Interpret metrics in Azure Monitor
- [ ] Configure log settings in Azure Monitor
- [ ] Query and analyze logs in Azure Monitor

Write ten KQL queries yourself (`where`, `summarize`, `project`, `ago()`, `render`). The exam shows queries and asks what they return.

### Session 24: alerts and insights

Docs: [Azure Monitor alerts overview](https://learn.microsoft.com/azure/azure-monitor/alerts/alerts-overview). Lab 11: Implement Monitoring. Anki tag `alerts`.

- [ ] Set up alert rules, action groups, and alert processing rules in Azure Monitor
- [ ] Configure and interpret monitoring of virtual machines, storage accounts, and networks by using Azure Monitor Insights

### Session 25: Azure Backup

Modules: [Introduction to Azure Backup](https://learn.microsoft.com/training/modules/intro-to-azure-backup/) and [Protect your virtual machines by using Azure Backup](https://learn.microsoft.com/training/modules/protect-virtual-machines-with-azure-backup/). Lab 10: Implement Data Protection. Anki tag `backup`.

- [ ] Create a Recovery Services vault
- [ ] Create an Azure Backup vault
- [ ] Create and configure a backup policy
- [ ] Perform backup and restore operations by using Azure Backup
- [ ] Configure and interpret reports and alerts for backups

Know which vault protects which data source: VMs, Azure Files and SQL in a VM go to a Recovery Services vault, disks and blobs to a Backup vault.

## Week 6: Site Recovery and exam preparation

### Session 26: Azure Site Recovery

Docs: [Set up disaster recovery for Azure VMs](https://learn.microsoft.com/azure/site-recovery/azure-to-azure-tutorial-enable-replication). Anki tag `site-recovery`.

- [ ] Configure Azure Site Recovery for Azure resources
- [ ] Perform a failover to a secondary region by using Site Recovery

Hands-on: replicate one small VM to another region and run a test failover into an isolated virtual network. Clean up afterwards, because replication keeps billing.

### Session 27: full practice run

- [ ] Take the practice assessment in one go, timed, without notes
- [ ] For every wrong answer, find the matching objective in this plan and re-read that unit
- [ ] Clear the Anki backlog

### Session 28: weak areas, domains 1 and 2

- [ ] Go back over every unticked objective of identities, governance and storage
- [ ] Redo the trickiest lab steps with CLI or PowerShell instead of the portal

### Session 29: weak areas, domains 3 to 5

- [ ] Go back over every unticked objective of compute, networking and monitoring
- [ ] Re-read the traps list below

### Session 30: final check

- [ ] Try the exam sandbox to get used to the interface
- [ ] Practise finding three pages fast on Microsoft Learn (a SKU comparison, a CLI reference, a limits page)
- [ ] Take the practice assessment one last time and book the exam if you're at 80% or more

## Traps for someone coming from AWS

- RBAC roles are assigned at a scope and inherited. There is no user-attached JSON policy like on AWS IAM, and permissions only add up.
- Azure Policy, RBAC and locks are three different things. Policy decides what resources may look like, RBAC decides who can act, locks block changes for everyone, Owners included.
- Microsoft Entra roles (Global Administrator, User Administrator) manage the directory. Azure RBAC roles manage resources. Being Global Administrator doesn't give access to subscriptions until you elevate.
- A storage account holds blobs, files, queues and tables, and its redundancy is set on the account, not per object.
- There is no NACL. NSGs are stateful and can sit on both the subnet and the NIC, and traffic must be allowed by both.
- Subnets span all zones in the region. Azure reserves five IPs in each subnet, not five in the VPC.
- Peering is not transitive. Spokes talk through a hub NVA or gateway, with UDRs.
- A VM must be placed in an availability set when it is created. You can't add an existing VM to one.
- "Stopped" from inside the OS still bills compute. Only "Stopped (deallocated)" stops compute billing.
- Basic SKU public IPs and Basic load balancers were retired on 30 September 2025. Older courses and question banks still mention them.
- For Azure Backup, the vault must be in the same region as the VMs it protects. For Site Recovery, the vault must be in a different region from the VMs it replicates (usually the target region).

## Sources

- Study guide for Exam AZ-104: https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-104
- Exam experience, including Microsoft Learn access: https://learn.microsoft.com/en-us/credentials/support/exam-duration-exam-experience
- AZ-104 course labs: https://microsoftlearning.github.io/AZ-104-MicrosoftAzureAdministrator/
- AZ-104 learning paths: https://learn.microsoft.com/en-us/training/paths/az-104-administrator-prerequisites/, https://learn.microsoft.com/en-us/training/paths/az-104-manage-identities-governance/, https://learn.microsoft.com/en-us/training/paths/az-104-manage-storage/, https://learn.microsoft.com/en-us/training/paths/az-104-manage-compute-resources/, https://learn.microsoft.com/en-us/training/paths/az-104-manage-virtual-networks/, https://learn.microsoft.com/en-us/training/paths/az-104-monitor-backup-resources/
