---
tags:
  - azure
  - az-900
  - d3-management-governance
status: to-review
source: microsoft-learn
---

# Tools for managing and deploying Azure resources

This lesson covers the ways you talk to Azure (the portal, Cloud Shell, the Azure CLI and Azure PowerShell), how Azure Arc brings non-Azure machines under the same management, and how Azure Resource Manager, ARM templates and Bicep let you deploy infrastructure as code. Exam questions here are mostly "which tool fits this situation", so focus on what makes each one different.

## Exam objectives covered

- Describe the Azure portal
- Describe Azure Cloud Shell, Azure CLI, and Azure PowerShell
- Describe the purpose of Azure Arc
- Describe infrastructure as code (IaC)
- Describe Azure Resource Manager (ARM) and ARM templates

## The Azure portal

The Azure portal is a web-based, unified console for creating and managing Azure resources through a graphical interface. You can build, manage and monitor anything from a single web app to a complex deployment, review costs and use guided wizards to create resources.

Points that come up in exam questions:

- It runs in any supported browser, with nothing to install.
- It is present in every Azure datacentre, which makes it resilient to the failure of one datacentre and keeps it close to users.
- It updates continuously and needs no downtime for maintenance.
- You can build custom dashboards that show the resources you care about, and share them with colleagues.
- The page header gives access to global search, Cloud Shell, notifications, settings, support and Azure Copilot.

The portal is ideal for exploring, one-off tasks and visual monitoring. It is not the right tool when you need the same steps repeated reliably, which is where scripts and templates come in.

## Azure Cloud Shell

Azure Cloud Shell is an interactive, authenticated terminal that runs in the browser. You choose Bash or PowerShell, and the Azure CLI and Azure PowerShell modules are already installed and signed in with your Azure identity.

- You open it from the Cloud Shell icon in the portal header, from shell.azure.com, from the Azure mobile app or from Visual Studio Code.
- Microsoft runs a temporary host for each user and session. There is nothing to install or patch.
- A session times out after 20 minutes without interactive activity.
- Your account has the permissions of a regular Linux user on that host.
- The host is free. If you want files to persist, Cloud Shell mounts a 5 GB Azure Files share as your `$HOME`, and normal storage charges apply.
- An ephemeral session needs no storage account at all. It is the fastest way to start, but everything you saved is deleted when the session ends.
- Before first use, the subscription must have the Microsoft.CloudShell resource provider registered.

## Azure CLI

The Azure CLI is a cross-platform command-line tool for running administrative commands against Azure. You can use it interactively or put commands in a script to automate repetitive tasks. It installs on Windows, macOS and Linux, runs in Cloud Shell and can run in a Docker container.

Commands follow a `az <group> <command> --parameter value` pattern, and output is JSON by default (table and other formats are available).

```bash
az account set --subscription "my subscription name"
az group create --name <ResourceGroupName> --location eastus
az account list --output table
```

The Learn module describes the Azure CLI as using Bash commands. More precisely, the CLI is a tool that runs inside whatever shell you start (cmd.exe on Windows, Bash on Linux or macOS, or PowerShell), and the scripting syntax around it follows that shell.

## Azure PowerShell

Azure PowerShell is the collection of official PowerShell modules for managing Azure. The current module is called Az. It contains thousands of commands, called cmdlets, which call the Azure Resource Manager REST API. Like the CLI, you can run cmdlets one by one or combine them in scripts.

- The Az module is cross-platform (Windows, Linux and macOS). PowerShell 7 or later is recommended, and Windows PowerShell 5.1 is also supported.
- It is available in Cloud Shell, as a local installation or in a Docker container.
- Cmdlets return .NET objects, which you can pipe into other cmdlets.
- The older AzureRM module is deprecated and no longer supported.

```powershell
New-AzResourceGroup -Name <ResourceGroupName> -Location eastus
Set-AzContext -Subscription <SubscriptionId>
```

### CLI or PowerShell?

Both tools reach the same Azure features through the same API. The choice mostly comes down to which syntax and scripting style your team already knows. The same task in each looks like this:

| Task | Azure CLI | Azure PowerShell |
| --- | --- | --- |
| Create a resource group | `az group create --name <ResourceGroupName> --location eastus` | `New-AzResourceGroup -Name <ResourceGroupName> -Location eastus` |
| List subscriptions | `az account list` | `Get-AzSubscription` |

The Learn module also mentions Azure Copilot (called Copilot in Azure in the module) as an AI assistant in the portal that helps explore services and draft commands. Treat its suggestions like any other script: check the permissions and changes before applying them in production.

## Azure Arc

Many organisations run servers in their own datacentre and in other clouds as well as in Azure. Each environment has its own tools, which makes consistent governance hard. Azure Arc extends Azure management to resources outside Azure by projecting them into Azure Resource Manager. Once connected, they appear in Azure like any other resource.

With Azure Arc you can:

- Manage your whole environment together, with non-Azure and on-premises resources visible in Azure Resource Manager.
- Manage virtual machines, Kubernetes clusters and databases as if they ran in Azure.
- Use familiar Azure services, like Azure Policy, Azure Monitor, Microsoft Defender for Cloud, RBAC and tags, wherever the resources live.
- Keep traditional IT operations while adding DevOps practices.
- Create custom locations on top of Arc-enabled Kubernetes clusters as targets for deploying Azure services.

### What Arc can manage outside Azure

| Resource type | Examples from the docs |
| --- | --- |
| Servers and virtual machines | Windows and Linux physical servers and VMs, plus VM lifecycle on Azure Local, VMware vCenter and System Center Virtual Machine Manager |
| Kubernetes clusters | Clusters running anywhere, with multiple supported distributions |
| Azure data services | SQL Managed Instance running on-premises, at the edge or in other clouds on Kubernetes |
| SQL Server | SQL Server instances hosted outside Azure |

The Learn module lists "Virtual machines (preview)" as a separate fifth item. The current Azure Arc overview groups servers and virtual machines together and no longer marks VM management as preview.

The Arc control plane features (management groups and tags, Azure Resource Graph search, RBAC, templates and extensions) are offered at no extra cost for Arc-enabled servers. Azure services you add on top, such as Azure Monitor or Defender for Cloud, are charged at their normal price.

## Infrastructure as code

Infrastructure as code (IaC) means describing your infrastructure in files and deploying it from those files instead of clicking through the portal. The code lives in source control next to the application code, gets versioned and reviewed, and anyone on the team can deploy an identical environment from it.

There are two styles:

- Imperative code lists the steps to run, in order. A script of Azure CLI or PowerShell commands is imperative.
- Declarative code describes the end state you want and lets the platform work out the steps. ARM templates and Bicep files are declarative.

The Learn module presents IaC as a progression: it can start with CLI or PowerShell scripts and grow into repeatable deployments with ARM templates and Bicep.

## Azure Resource Manager

Azure Resource Manager (ARM) is the deployment and management service for Azure. Every request, whether from the portal, the CLI, PowerShell, the REST API or an SDK, goes to Resource Manager. It authenticates and authorises the request, then forwards it to the right Azure service. Because all tools use the same API, you get the same results and capabilities whichever tool you use. Microsoft says new API features reach the portal within 180 days of release.

With Resource Manager you can:

- Manage infrastructure through declarative templates rather than scripts.
- Deploy, manage and monitor the resources of a solution as a group.
- Redeploy a solution throughout its lifecycle and get a consistent result.
- Define dependencies so resources deploy in the right order.
- Apply access control through RBAC, which is built into the platform.
- Apply tags to organise resources and report costs by tag.

Resource Manager is also where locks, policies and tags are applied. Management settings can be set at four scopes (management group, subscription, resource group and resource), and lower scopes inherit settings from higher ones.

## ARM templates

An ARM template is a JSON file that declares the resources you want to deploy and their properties. Resource Manager validates the template before it starts, then creates the resources in the right order, in parallel where it can.

Main sections of a template:

| Section | Purpose |
| --- | --- |
| Parameters | Values supplied at deployment time, so one template fits several environments |
| Variables | Values reused within the template |
| User-defined functions | Custom functions to simplify expressions |
| Resources | The resources to deploy |
| Outputs | Values returned after deployment |

Benefits Microsoft highlights:

- Declarative syntax, so you state what to deploy rather than how.
- Repeatable results. Templates are idempotent, so deploying the same template many times gives the same resource types in the same state.
- Orchestration of dependencies and parallel deployment by Resource Manager.
- Modular files, with linked and nested templates.
- Extensibility through deployment scripts written in PowerShell or Bash.
- Built-in validation and a what-if operation to preview changes before deploying.
- Deployment history that you can review in the portal.
- Template specs, which store a template as an Azure resource so others can deploy it but not change it.

## Bicep

Bicep is a domain-specific language with declarative syntax for deploying Azure resources. It offers the same capabilities as an ARM template with simpler, shorter syntax, and Microsoft's ARM template docs recommend looking at Bicep first when you choose an IaC option. During deployment, Bicep is converted into an ARM JSON template, and any resource type, API version or property that is valid in an ARM template is valid in Bicep.

- It supports all resource types and API versions as soon as they are released.
- It manages dependencies automatically when one resource refers to another by its symbolic name.
- It has no state file to manage, because Azure stores the state.
- It supports modules for reuse and the what-if operation to preview changes.
- It is free and open source, and supported by Microsoft Support.

The same storage account in Bicep, taken from Microsoft's Bicep overview:

```bicep
param location string = resourceGroup().location
param storageAccountName string = 'toylaunch${uniqueString(resourceGroup().id)}'

resource storageAccount 'Microsoft.Storage/storageAccounts@2023-05-01' = {
  name: storageAccountName
  location: location
  sku: {
    name: 'Standard_LRS'
  }
  kind: 'StorageV2'
  properties: {
    accessTier: 'Hot'
  }
}
```

The equivalent ARM template needs a `$schema`, a `parameters` object, a `resources` array and bracketed expressions like `[parameters('location')]`, which is why Bicep is easier to read.

## Coming from AWS

Microsoft's AWS comparison maps the AWS Management Console to the Azure portal, AWS CloudShell to Azure Cloud Shell, and the AWS CLI and AWS Tools for PowerShell to the Azure CLI and Azure PowerShell. AWS CloudFormation and the AWS CDK map to Azure Resource Manager, Bicep and deployment stacks. ARM templates are described as similar to CloudFormation templates, and a deployment stack is the closest Azure equivalent to a CloudFormation stack because it tracks which resources a template manages. For hybrid scenarios, AWS Outposts maps to Azure Local, while Azure Arc is the tool that extends Azure management to on-premises and multicloud resources.

## Exam tips

- "Graphical interface", "dashboards" or "no command line" point to the Azure portal. "Browser-based command line with nothing to install" points to Cloud Shell.
- Cloud Shell offers both Bash and PowerShell, and both the Azure CLI and Azure PowerShell work inside it.
- The Azure CLI and Azure PowerShell are functionally equivalent. Neither is more capable than the other for AZ-900 purposes.
- Every management request goes through Azure Resource Manager, whichever tool sends it.
- Azure Arc manages resources outside Azure. It doesn't migrate them into Azure.
- ARM templates are JSON and declarative. Bicep is a simpler language that compiles to ARM JSON. Both are idempotent.
- Imperative means step-by-step scripts, declarative means describe the end state. IaC questions often hinge on that word.

## Check yourself

1. An admin on a locked-down laptop needs to run a quick Azure CLI command without installing anything. What should they use?
   <details><summary>Answer</summary>Azure Cloud Shell, which runs in the browser with the CLI preinstalled and already authenticated.</details>
2. A company has 300 Linux servers in its own datacentre and wants to apply the same Azure Policy rules and inventory to them as to its Azure VMs. Which service do they need?
   <details><summary>Answer</summary>Azure Arc. Arc-enabled servers are projected into Azure Resource Manager and can then be governed with Azure Policy and other Azure tools.</details>
3. You deploy the same ARM template twice to a resource group without changing it. What happens the second time?
   <details><summary>Answer</summary>Nothing changes. Templates are idempotent, so resources already in the declared state are left as they are.</details>
4. A team writes a PowerShell script that creates a VNet, then a subnet, then a VM, step by step. Is this declarative or imperative?
   <details><summary>Answer</summary>Imperative. The script lists the steps. A declarative ARM template or Bicep file would only describe the desired end state.</details>
5. Why do you get the same result creating a VM from the portal, the CLI or PowerShell?
   <details><summary>Answer</summary>All three send their requests to Azure Resource Manager, which authenticates, authorises and processes them through the same API.</details>
6. A user starts Cloud Shell with the "No storage account required" option, saves a script, closes the window and reopens Cloud Shell the next day. Where is the script?
   <details><summary>Answer</summary>It is gone. Ephemeral sessions have no file share, so saved files are deleted when the session ends.</details>
7. What happens to a Bicep file when you deploy it?
   <details><summary>Answer</summary>It is converted into an ARM JSON template, which Resource Manager then deploys.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-features-tools-manage-deploy-azure-resources/
- https://learn.microsoft.com/training/modules/describe-features-tools-manage-deploy-azure-resources/2-describe-interacting-azure
- https://learn.microsoft.com/training/modules/describe-features-tools-manage-deploy-azure-resources/3-describe-purpose-of-azure-arc
- https://learn.microsoft.com/training/modules/describe-features-tools-manage-deploy-azure-resources/4-describe-azure-resource-manager-azure-arm-templates
- https://learn.microsoft.com/azure/azure-portal/azure-portal-overview
- https://learn.microsoft.com/azure/cloud-shell/overview
- https://learn.microsoft.com/azure/cloud-shell/get-started/ephemeral
- https://learn.microsoft.com/cli/azure/what-is-azure-cli
- https://learn.microsoft.com/powershell/azure/what-is-azure-powershell
- https://learn.microsoft.com/azure/azure-arc/overview
- https://learn.microsoft.com/azure/azure-resource-manager/management/overview
- https://learn.microsoft.com/azure/azure-resource-manager/templates/overview
- https://learn.microsoft.com/azure/azure-resource-manager/bicep/overview
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/resources
