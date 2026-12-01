---
tags:
  - azure
  - az-900
  - d3-management-governance
status: to-review
source: microsoft-learn
---

# Cost management in Azure

This lesson explains what drives the price of Azure resources, how to estimate a bill before you deploy anything, how to watch and control spending once resources run, and how tags help you report on that spending. Cost questions on the exam are usually scenario based: you are given a need (estimate, alert, allocate, enforce) and must pick the right tool.

## Exam objectives covered

- Describe factors that can affect costs in Azure
- Explore the pricing calculator
- Describe cost management capabilities in Azure
- Describe the purpose of tags

## Factors that affect costs

Azure uses a consumption model. You rent compute, storage and networking, Azure meters what you use during the billing cycle, and you pay for that usage. Use more this month and you pay more. Release resources and the charges stop. Microsoft Learn groups the main cost drivers into six factors.

| Factor | What it means | Example |
| --- | --- | --- |
| Resource type | The service, its settings and its tier all change the price | A storage account's price depends on the kind of data, the access speed, the number of copies kept and the region |
| Consumption | Pay-as-you-go by default, with discounts if you commit | A VM that runs all month costs more than one that runs a week |
| Maintenance | Resources you forget about keep billing | Deleting a VM can leave its disks and network interface behind |
| Geography | Prices differ by region because power, labour, taxes and fees differ | The same VM can cost more in one region than in another |
| Subscription type | Some offers include free allowances or credit | The free account gives 12 months of selected free services, credit for the first 30 days and more than 25 always-free products |
| Azure Marketplace | Third-party solutions add the vendor's charges to the Azure ones | A preconfigured appliance VM bills both the Azure compute and the vendor licence |

Grouping related resources in one resource group makes clean-up easier, because deleting the group deletes everything in it.

### Network traffic and billing zones

Bandwidth means data moving into and out of Azure datacentres, and between them. According to the current bandwidth pricing page:

- Data transfer into Azure is free.
- Data transfer within the same availability zone is free.
- The first 100 GB per month of internet egress is free in every region.
- Beyond that, outbound transfer is priced by zone. A zone here is a geographical grouping of regions for billing (Zone 1 is North America and Europe, Zone 2 covers Asia, Oceania, the Middle East and Africa, Zone 3 is South America).

A billing zone is not an availability zone. An availability zone is a physically separate location inside one region with its own power, cooling and network. A billing zone only exists to set data transfer prices. Moving data between regions inside Europe is cheaper than moving it from Europe to another continent.

### Discounts on consumption

The skills list folds pricing options into the consumption factor, and the Learn module gives them their own unit. Know which one fits which workload.

| Option | Commitment | Best for | Maximum saving quoted by Microsoft |
| --- | --- | --- | --- |
| Pay-as-you-go | None | Unpredictable or short-lived workloads | None |
| Reservations | A specific resource for one or three years | Stable workloads that run all the time, like a production database | Up to 72% compared with pay-as-you-go |
| Azure savings plan for compute | An hourly spend amount for one or three years | Steady compute use that moves between VM sizes or services | Up to 65% from pay-as-you-go prices |
| Spot Virtual Machines | None, but Azure can evict the VM when it needs the capacity back | Interruptible jobs like batch processing or test runs | Not quoted on the pages used here |

Azure Hybrid Benefit is another lever. It lets you reuse on-premises Windows Server and SQL Server licences, or Red Hat and SUSE Linux subscriptions, to lower the price of Azure resources.

## The pricing calculator

The Azure pricing calculator is a free web tool that estimates what a set of Azure services will cost. You add products (VMs, App Service plans, databases, storage, bandwidth), pick region, tier, redundancy and pricing model, and the calculator shows a monthly estimate. You can price one resource, a full solution or one of the example scenarios.

Key points for the exam:

- The calculator is for planning only. Adding a service to an estimate provisions nothing and costs nothing.
- The figures are estimates. Your actual price can vary with your agreement, purchase date and currency exchange rate.
- It works without signing in. Microsoft describes it as the only unauthenticated experience for budgeting a deployment. Signing in shows prices from your own agreement with Microsoft.
- You can compare options side by side, for example the same architecture in two regions or with two redundancy levels, before committing.

A typical use is to model a new web application (one App Service plan, a managed database and some storage), use the result as the baseline for budget approval, and revisit it when the design changes.

The Total Cost of Ownership (TCO) calculator has been retired, according to the current Learn module, and is no longer part of the skills list.

## Microsoft Cost Management

Cost Management is a set of FinOps tools for analysing, monitoring and optimising Microsoft Cloud costs. Anyone with access to a billing account, management group, subscription or resource group can open it from that scope in the Azure portal. It is separate from Billing, which is where you pay invoices, manage payment methods and review credits.

### Cost analysis

Cost analysis is the reporting view. You can explore costs by subscription, resource group, service, region, resource, tag and billing period, see accumulated costs over time and compare them against a budget. Typical uses are spotting a spend jump after a deployment, finding idle resources in non-production subscriptions and checking that tags and budgets work as intended. For larger reports, Cost Management also offers Power BI and data exports.

### Budgets

A budget sets a spending target for a scope and sends alerts as you approach or pass it.

- You can create budgets at management group, subscription or resource group scope, and at several billing scopes depending on your agreement.
- The reset period is monthly, quarterly or annual (or aligned to your billing period for some subscription types).
- Filters let you target specific costs, like one resource group or one service.
- Each budget needs at least one threshold (a percentage of the budget) and an email recipient. You can add up to five thresholds and five email addresses.
- An alert can be based on actual cost or on forecast cost. A forecast alert warns you that you are likely to exceed the budget before it happens.
- Cost data usually arrives within 8 to 24 hours, and budgets are evaluated every 24 hours, so alerts are not real time.

A budget on its own does not stop anything. When a threshold is met, resources keep running and you keep consuming. To act automatically, attach an action group (only at subscription or resource group scope). The action group can call an Automation runbook, a function or a webhook, for example to shut down non-production VMs at 90% of the budget.

### Cost alerts

Cost alerts gather the different alert types in one place. The current product documentation lists:

- Budget alerts, when cost or forecast cost passes a budget threshold.
- Anomaly alerts, when daily usage spikes or dips unexpectedly (subscriptions only).
- Scheduled alerts, which email a saved cost view daily, weekly or monthly.
- EA commitment balance alerts, sent automatically at 90% and 100% of an Enterprise Agreement prepayment.
- Invoice alerts, for Microsoft Customer Agreement billing profiles and Microsoft Online Services Program (MOSP) subscriptions.

The Learn module still lists three types (budget, credit and department spending quota alerts). Credit alerts correspond to the EA commitment balance alerts above, and department quotas are an EA-only feature. Follow the product doc list, but recognise the older names if a question uses them.

Cost Management also shows Azure Advisor cost recommendations, which are updated daily. Advisor is covered in the monitoring lesson.

## Tags

A tag is a name-value pair of metadata that you attach to a resource, a resource group or a subscription, like `Environment = Production` or `CostCenter = 1234`. Tags don't change how a resource behaves. They let you find, group and report on resources across resource groups and subscriptions.

### What tags are used for

Microsoft lists six common uses:

- Finding and acting on resources that belong to a workload, environment, team or owner.
- Grouping costs for reporting, chargeback to internal cost centres, budgets and forecasts.
- Marking how critical a resource is to operations, which helps when defining SLAs.
- Classifying data by security level, like public or confidential.
- Identifying resources that fall under a compliance requirement such as ISO 27001.
- Driving automation, for example a pipeline that only acts on resources tagged with a given application name.

A sensible starter set is `Environment`, `Owner`, `CostCenter` and `Workload`.

### Rules and limits

| Rule | Detail |
| --- | --- |
| Where you can tag | Resources, resource groups and subscriptions, but not management groups |
| Maximum tags | 50 name-value pairs per resource, resource group or subscription (a few resource types allow only 15) |
| Name length | 512 characters (128 for storage accounts) |
| Value length | 256 characters |
| Case | Tag names are case-insensitive for operations, tag values are case-sensitive |
| Support | Not every resource type supports tags, and classic resources don't |
| Security | Tags are stored as plain text and show up in cost reports, logs and exported templates, so never put secrets in them |

### Inheritance

Resources do not inherit tags from their resource group or subscription. A tag on a resource group stays on the resource group. You have two ways around this:

- Azure Policy has built-in definitions such as "Inherit a tag from the resource group" and "Inherit a tag from the subscription", which copy the tag onto resources when they are created or updated. A remediation task can fix existing resources.
- Cost Management has a tag inheritance setting that copies subscription and resource group tags onto resources in cost data only. The tags are not written to the resources themselves, so other services (Azure Policy included) can't see them.

### Managing tags

You can add, change or remove tags in the Azure portal, Azure PowerShell, the Azure CLI, ARM templates or the REST API. To enforce a tagging standard, use Azure Policy, for example "Require a tag on resources" (deny effect) or "Add a tag to resources" (modify effect). The Tag Contributor role lets someone manage tags without having access to the resource itself.

## Coming from AWS

Microsoft's AWS comparison maps AWS Billing and Cost Management and AWS Cost Explorer to Microsoft Cost Management, and AWS Cost and Usage Reports to the Cost details APIs and exports. AWS Resource Groups and Tag Editor map to Azure resource groups and tags. Two differences matter. Deleting an Azure resource group deletes every resource in it, while deleting an AWS resource group leaves the resources alone. Azure tag names are case-insensitive but values are case-sensitive, whereas AWS treats both keys and values as case-sensitive. Neither platform propagates tags from parent to child by default, and in Azure you add inheritance with Azure Policy.

## Exam tips

- If the scenario is "estimate before deploying", the answer is the pricing calculator. If it is "track or control what is already running", the answer is Cost Management.
- A budget alert notifies people but does not stop resources. Automatic shutdown needs an action group attached to the budget.
- Inbound data transfer is free and outbound is charged. Watch for questions that swap the two.
- Billing zones and availability zones are different things. Only billing zones affect data transfer prices.
- Tags are not inherited by default. Policy can apply or copy them, and Cost Management tag inheritance only affects cost data.
- You cannot tag a management group, and you cannot exceed 50 tags on a resource.
- Reservations suit a fixed, always-on resource, savings plans suit steady compute spend that moves around, and Spot suits work that can be interrupted.
- The TCO calculator is retired. If an older practice question mentions it, the topic is out of date.

## Check yourself

1. Your team wants to know what a three-tier app will cost in West Europe compared with North Europe before anything is deployed. Which tool do you use?
   <details><summary>Answer</summary>The Azure pricing calculator. It estimates costs for resources you configure, provisions nothing and can compare regions and tiers.</details>
2. A manager sets a 1,000 USD monthly budget on a dev subscription with an alert at 100%. Spending reaches 1,000 USD on the 20th. What happens to the running VMs?
   <details><summary>Answer</summary>Nothing. The alert emails the recipients, but budgets don't stop resources. To shut them down automatically, the budget needs an action group that runs automation.</details>
3. You tag a resource group `CostCenter = 42`. A VM inside the group shows no tags. Why, and how can you fix it?
   <details><summary>Answer</summary>Resources don't inherit tags from their resource group. Assign the built-in Azure Policy "Inherit a tag from the resource group" and run a remediation task for existing resources.</details>
4. A company copies 5 TB of data into Azure Blob Storage, then serves it to users on the internet. Which part of the data movement is free?
   <details><summary>Answer</summary>The upload. Inbound data transfer is free. Outbound internet egress is charged after the first 100 GB per month.</details>
5. A production SQL workload runs 24 hours a day with no planned changes for three years. Which pricing option gives the biggest discount?
   <details><summary>Answer</summary>A three-year reservation, which Microsoft says can save up to 72% compared with pay-as-you-go.</details>
6. Name two ways tags help with cost management.
   <details><summary>Answer</summary>Grouping costs in cost analysis by a tag (for example per cost centre or environment) and scoping budgets or chargeback reports to tagged resources.</details>
7. Finance wants a warning before the monthly budget is exceeded, based on current spending trends. Which budget alert type fits?
   <details><summary>Answer</summary>A forecasted budget alert, which fires when projected cost is expected to pass the threshold.</details>
8. Which of these can you tag: a management group, a subscription, a resource group, a VM?
   <details><summary>Answer</summary>The subscription, the resource group and the VM. Management groups can't be tagged.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-cost-management-azure/
- https://learn.microsoft.com/training/modules/describe-cost-management-azure/2-describe-factors-affect-costs-azure
- https://learn.microsoft.com/training/modules/describe-cost-management-azure/3-compare-pricing-total-cost-of-ownership-calculators
- https://learn.microsoft.com/training/modules/describe-cost-management-azure/6-describe-azure-tool
- https://learn.microsoft.com/training/modules/describe-cost-management-azure/7-describe-purpose-of-tags
- https://learn.microsoft.com/training/modules/describe-cost-management-azure/7a-describe-cost-optimization-options
- https://learn.microsoft.com/training/modules/describe-cost-management-azure/9-summary
- https://learn.microsoft.com/azure/cost-management-billing/costs/overview-cost-management
- https://learn.microsoft.com/azure/cost-management-billing/costs/tutorial-acm-create-budgets
- https://azure.microsoft.com/pricing/details/bandwidth/
- https://learn.microsoft.com/azure/azure-resource-manager/management/tag-resources
- https://learn.microsoft.com/azure/azure-resource-manager/management/tag-policies
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/resources
