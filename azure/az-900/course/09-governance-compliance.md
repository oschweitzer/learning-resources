---
tags:
  - azure
  - az-900
  - d3-management-governance
status: to-review
source: microsoft-learn
---

# Governance and compliance

This lesson covers three tools that keep an Azure estate under control. Microsoft Purview governs and protects data, Azure Policy enforces rules on how resources are configured, and resource locks stop critical resources from being deleted or changed by mistake. The exam likes to test where one tool ends and the next begins, especially Policy versus RBAC versus locks.

## Exam objectives covered

- Describe the purpose of Microsoft Purview in Azure
- Describe the purpose of Azure Policy
- Describe the purpose of resource locks

## Microsoft Purview

Microsoft Purview is a family of solutions for governing, protecting and managing data wherever it lives: on-premises, in several clouds and in software as a service (SaaS) apps. It gives an organisation one view of its data, finds where sensitive data sits and helps meet regulatory requirements. It also protects data used in AI apps, such as Copilot experiences and agents.

### Solution areas

The current Purview documentation groups the product into three areas.

| Area | What it does | Example solutions |
| --- | --- | --- |
| Data security | Protects sensitive data through its lifecycle and prevents leaks | Data Loss Prevention, Information Protection, Insider Risk Management |
| Data governance | Maps and catalogues the data estate so people can find and trust data | Data Map, Unified Catalog |
| Data compliance | Helps meet regulatory and legal requirements | Compliance Manager, Audit, eDiscovery, Records Management, Data Lifecycle Management |

Several capabilities are shared across these areas, such as classifiers and sensitivity labels. Everything is managed from the Microsoft Purview portal.

The Learn module describes two areas instead of three, "risk and compliance" and "unified data governance". The current product documentation splits the first one into data security and data compliance. The underlying ideas haven't changed.

### What to remember for the exam

According to the Learn module, Purview gives you:

- Automated data discovery across the estate.
- Classification of sensitive data.
- End-to-end data lineage (where data came from and where it goes).

The governance side can scan data in Azure, SQL and Hive databases, on-premises stores and other clouds such as Amazon S3, and build an up-to-date map of the data estate. The risk and compliance side relies heavily on Microsoft 365 services such as Teams, OneDrive and Exchange. In short, Purview is about data, not about how Azure resources are configured.

## Azure Policy

Azure Policy lets you create, assign and manage rules that control or audit your resources. It evaluates resources against those rules, shows which ones are non-compliant in a compliance dashboard, can block non-compliant deployments and can fix some resources automatically.

Typical uses:

- Allow deployments only in approved regions.
- Allow only certain VM sizes or storage SKUs.
- Require a tag on every resource, or add a tag if it is missing.
- Require resources to send diagnostic logs to a Log Analytics workspace.

### Definitions, initiatives and assignments

| Object | What it is |
| --- | --- |
| Policy definition | One rule written in JSON. It has conditions and one effect that applies when the conditions match. Azure ships many built-in definitions, like Allowed locations. |
| Initiative definition | A group of policy definitions that work towards one goal. SDKs and the CLI call it a policy set (`PolicySet`). |
| Assignment | A definition or initiative applied to a scope: a management group, subscription, resource group or single resource. |

Assignments are inherited. Assign a policy to a subscription and it applies to every resource group and resource in that subscription, including resources created later. You can exclude a child scope from an assignment. Parameters make one definition reusable, for example the same Allowed locations policy with a different list of regions per subscription.

Microsoft recommends assigning initiatives even when you start with one policy, because you can add more definitions later without creating new assignments. The Learn module's example is the initiative named Enable Monitoring in Azure Security Center, and the current product docs use the same example under the name Enable Monitoring in Microsoft Defender for Cloud.

### Effects

The effect decides what happens when a resource matches the rule. The current list of effects is addToNetworkGroup, append, audit, auditIfNotExists, deny, denyAction, deployIfNotExists, disabled, manual, modify and mutate. For AZ-900 these are the ones worth knowing:

| Effect | What it does |
| --- | --- |
| deny | Blocks the create or update request |
| audit | Allows the request and flags the resource as non-compliant |
| modify | Changes the request during create or update, for example adding a missing tag, and can fix existing resources through a remediation task |
| append | Adds a tag or value on create or update but can't remediate existing resources (modify is the newer option) |
| deployIfNotExists | Deploys related compliant resources after a create or update |
| auditIfNotExists | Flags a resource as non-compliant based on the properties of a related (child or extension) resource |
| denyAction | Blocks specific actions, like deleting a critical resource |
| disabled | Stops the rule from being evaluated |

Microsoft advises starting with audit before switching to deny, so you can see the impact without breaking existing automation.

### When evaluation happens

Azure Policy evaluates a resource when it is created or updated, when a new assignment or an updated definition reaches its scope, and during a standard compliance scan every 24 hours. That means existing resources are checked too, not only new ones. A VM created before an Allowed VM sizes policy will show up as non-compliant, but the policy won't delete or resize it.

### Azure Policy versus Azure RBAC

Azure RBAC controls what a user is allowed to do. Azure Policy controls what state a resource is allowed to be in, regardless of who makes the change. Even an Owner cannot create a resource that a deny policy forbids. The two work together: RBAC decides who, Policy decides what.

Azure Policy also works beyond Azure. With Azure Arc, you can apply the same policies to servers and Kubernetes clusters running on-premises or in other clouds.

## Resource locks

A resource lock stops users from accidentally deleting or changing a resource. It applies to everyone, whatever their role. Even an Owner must remove the lock before doing the blocked action.

### Lock types

| Name in the portal | Name in CLI, PowerShell and templates | Effect |
| --- | --- | --- |
| Delete | CanNotDelete | Users can read and modify the resource but can't delete it |
| Read-only | ReadOnly | Users can read the resource but can't modify or delete it, similar to giving everyone the Reader role |

### Scope and inheritance

You can lock a subscription, a resource group or a single resource. You can't lock a management group. A lock on a parent applies to every resource inside it, including resources added later, and the most restrictive lock in the chain wins. If one resource in a resource group has a Delete lock, an attempt to delete the whole group fails completely. Azure doesn't do a partial deletion.

### Managing locks

You manage locks in the portal (the Locks page under a resource's Settings, called Resource locks at subscription level), with Azure PowerShell, the Azure CLI, ARM templates, Bicep or the REST API. Creating or deleting a lock requires `Microsoft.Authorization/locks/*` permissions, which the Owner and User Access Administrator roles include.

Changing a locked resource is a two-step process: remove the lock, then do the change you are allowed to do.

```bash
az lock create --name LockGroup --lock-type CanNotDelete --resource-group exampleresourcegroup
```

### What locks don't do

Locks only apply to control plane operations, the management requests sent to Azure Resource Manager. They don't block data plane operations. A Read-only lock on a SQL logical server stops someone from deleting or reconfiguring the server, but users can still insert and delete rows in the database. A lock on a storage account doesn't protect the blobs inside it from being deleted through the data plane.

Read-only locks can also have side effects, because some operations that look harmless use POST requests that the lock blocks. For example, a Read-only lock on a resource group containing a VM prevents anyone from starting or restarting the VM. Locks also don't stop a subscription from being cancelled.

## Coming from AWS

Microsoft's AWS comparison maps AWS Config to Azure Policy (with Change Analysis for tracking configuration changes), and notes that Azure Policy handles both bulk remediation of existing resources and automatic remediation of new ones. AWS Organizations maps to Azure management groups, which are also a scope you can assign policies to. AWS Control Tower maps to Azure Lighthouse and Azure landing zones. The comparison pages list no AWS equivalent for Microsoft Purview or for resource locks. The nearest idea they mention is that deny settings on Azure deployment stacks resemble CloudFormation stack policies.

## Exam tips

- "Prevent accidental deletion" points to a resource lock (CanNotDelete). "Prevent resources being created in the wrong region" points to Azure Policy.
- Locks override RBAC. An Owner still has to remove the lock first.
- A ReadOnly lock blocks changes as well as deletion. CanNotDelete still allows changes.
- Policies and locks are both inherited from parent scopes. Tags are not.
- Azure Policy checks existing resources and reports them as non-compliant, but a deny effect only blocks new creates and updates.
- An initiative is a group of policy definitions. If a question says "group policies to track compliance for one goal", the answer is an initiative.
- Purview is about data governance, classification and compliance. It does not enforce resource configuration, which is Azure Policy's job.
- Azure Blueprints is not in the current skills list. Microsoft's documentation says it is being retired on 31 January 2027, with a phased retirement that began on 31 July 2026.

## Check yourself

1. Your company must keep all resources in EU regions. A developer with the Owner role tries to create a VM in East US. What stops them?
   <details><summary>Answer</summary>An Azure Policy assignment using the Allowed locations definition with a deny effect. Policy applies whatever the user's role.</details>
2. A production resource group must never be deleted, but admins still need to change VM sizes inside it. Which lock do you apply, and where?
   <details><summary>Answer</summary>A CanNotDelete (Delete) lock on the resource group. It is inherited by every resource in the group and still allows modifications.</details>
3. A Read-only lock is applied to a resource group. The next morning, nobody can start the VMs in it. Why?
   <details><summary>Answer</summary>Starting a VM is a POST request to Resource Manager, and a Read-only lock blocks it. Read-only locks can block operations that don't look like changes.</details>
4. An auditor wants to know where sensitive customer data is stored across Azure, on-premises SQL Server and Amazon S3. Which service helps?
   <details><summary>Answer</summary>Microsoft Purview, which discovers and classifies data across on-premises, multicloud and SaaS sources and maps the data estate.</details>
5. You need 20 related security rules to be assigned and tracked together as one compliance goal. What do you create?
   <details><summary>Answer</summary>An Azure Policy initiative containing the 20 policy definitions, then one assignment of that initiative.</details>
6. A policy requiring a CostCenter tag is assigned with an audit effect. 200 existing resources have no tag. What happens to them?
   <details><summary>Answer</summary>They stay as they are and appear as non-compliant in the compliance view. Audit does not block or change anything. A modify policy with a remediation task could add the tag.</details>
7. Can a storage account lock stop someone deleting blobs through the Blob service endpoint?
   <details><summary>Answer</summary>No. Locks only apply to control plane operations. Deleting blobs through the data plane is not blocked.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-features-tools-azure-for-governance-compliance/
- https://learn.microsoft.com/training/modules/describe-features-tools-azure-for-governance-compliance/1-introduction
- https://learn.microsoft.com/training/modules/describe-features-tools-azure-for-governance-compliance/2-describe-purpose-microsoft-purview
- https://learn.microsoft.com/training/modules/describe-features-tools-azure-for-governance-compliance/3-describe-purpose-azure-policy
- https://learn.microsoft.com/training/modules/describe-features-tools-azure-for-governance-compliance/4-describe-purpose-resource-locks
- https://learn.microsoft.com/purview/purview
- https://learn.microsoft.com/azure/governance/policy/overview
- https://learn.microsoft.com/azure/governance/policy/concepts/effect-basics
- https://learn.microsoft.com/azure/azure-resource-manager/management/lock-resources
- https://learn.microsoft.com/azure/governance/blueprints/blueprint-retirement
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/resources
