---
tags:
  - azure
  - az-900
  - d3-management-governance
status: to-review
source: microsoft-learn
---

# Monitoring tools in Azure

This lesson covers the three monitoring tools in the skills list. Azure Advisor tells you what to improve, Azure Service Health tells you whether Azure itself has a problem that affects you, and Azure Monitor collects and analyses telemetry from your own resources and applications, with Log Analytics, alerts and Application Insights as its main features. The exam often describes a symptom and asks which of these tools to open first.

## Exam objectives covered

- Describe the purpose of Azure Advisor
- Describe Azure Service Health
- Describe Azure Monitor, including Log Analytics, Azure Monitor alerts, and Azure Monitor Application Insights

## Azure Advisor

Azure Advisor is a personalised best-practice assistant built into the Azure portal. It analyses the configuration and usage of your resources and suggests changes, each with a recommended action you can apply directly or follow through documentation.

The Advisor dashboard shows recommendations for all your subscriptions, and you can filter by subscription or resource type. Recommendations fall into five categories.

| Category | What it looks for |
| --- | --- |
| Reliability | Risks to the continuity of business-critical applications |
| Security | Threats and vulnerabilities that could lead to breaches (Advisor includes recommendations from Microsoft Defender for Cloud) |
| Performance | Ways to speed up your applications |
| Cost | Ways to optimise and reduce overall Azure spending |
| Operational excellence | Process and workflow efficiency, manageability and deployment best practices |

A few details worth knowing:

- You can see recommendations if you are Owner, Contributor or Reader on the subscription, resource group or resource.
- You can postpone, dismiss or mark a recommendation as completed. After you act on one, Advisor can take up to a day to notice.
- You can set up alerts so Advisor notifies you of new recommendations, using the same action groups as Azure Monitor.
- Cost Management shows Advisor's cost recommendations too, and they are updated daily.

Advisor reviews and recommends. It does not enforce anything, which is the job of Azure Policy.

## Azure Service Health

Azure Service Health keeps you informed about problems on Microsoft's side. It combines three views that go from global to a single resource.

| View | Scope | What it shows |
| --- | --- | --- |
| Azure status | All of Azure, all regions, public | Widespread incidents. Anyone can open it without signing in. |
| Service Health | The services and regions you use | Personalised service issues, planned maintenance and advisories, with alerts |
| Resource Health | One specific resource, such as a VM | Whether that resource is healthy right now and its recent history |

### Azure status

The Azure status page (azure.status.microsoft) is a public, global view of service health. Microsoft only posts there for broad events: an issue affecting multiple services across one or more regions, an issue that stops customers reaching the portal or Service Health, or a wide issue where Microsoft can't yet tell who is affected. For everything else, notifications are targeted through Service Health, which is why Microsoft recommends that Azure users rely on Service Health rather than the status page.

### Service Health

Service Health is the personalised dashboard in the portal. Because you are signed in, it only shows events for the services and regions you use. It tracks five event types:

- Service issues, problems affecting you now.
- Planned maintenance that may affect availability later.
- Health advisories, like a feature being deprecated or a required upgrade.
- Security advisories.
- Billing updates.

Events stay in Health history for up to 90 days after they become inactive. The real value is Service Health alerts. They are activity log alerts in Azure Monitor and can notify you by email, SMS, push notification or webhook through an action group, so you hear about an outage before your users do.

### Resource Health

Resource Health looks at individual resources. It reports one of four states:

| Status | Meaning |
| --- | --- |
| Available | No event detected that affects the resource |
| Unavailable | A platform event (from Azure, like unplanned host reboot) or a non-platform event (from you, like stopping a VM) affects the resource |
| Unknown | No information for more than 10 minutes, common when a VM is deallocated |
| Degraded | The resource is still available but performing worse |

Resource Health tells you whether a problem is on Azure's side or yours, and shows times when Azure problems made your resource unavailable, which helps you check whether an SLA was breached. The portal shows up to 30 days of history for a resource. For platform outages on VMs, root cause details can appear within 72 hours.

## Azure Monitor

Azure Monitor is Microsoft's observability service for collecting, analysing and acting on telemetry from Azure, on-premises and other clouds. It brings metrics, logs, traces and events together and feeds them into dashboards, queries, alerts and automation.

What it covers:

- Azure resources, whose logs and metrics are collected and shown in each service's portal pages.
- Infrastructure, such as VMs and Kubernetes clusters.
- Applications, through Application Insights.
- Hybrid environments, with Azure Arc connecting machines outside Azure.

Azure Monitor stores data in two kinds of workspace. A Log Analytics workspace holds logs and traces, which you query with Kusto Query Language (KQL). An Azure Monitor workspace holds Prometheus and OpenTelemetry metrics, which you query with PromQL. Azure Monitor also includes autoscale, which adds or removes resources based on metrics or a schedule.

### Log Analytics

Log Analytics is the tool in the Azure portal for writing and running queries against data in Azure Monitor Logs. It has two modes:

- Simple mode, a spreadsheet-like view where you point and click to filter, sort and aggregate.
- KQL mode, where you write full Kusto Query Language queries.

You open it by selecting Logs in Azure Monitor, in a Log Analytics workspace or on a specific resource. Starting from a resource limits the data to that resource. Use it for anything from finding every error in the last hour to charting trends over months. You can also turn a query into an alert rule directly from Log Analytics.

Don't confuse the two names: Log Analytics is the query tool, and a Log Analytics workspace is where the log data is stored.

### Azure Monitor alerts

An alert tells you when monitoring data shows a possible problem, so you can act before users notice. It has two parts:

- An alert rule, which combines the resources to watch, the signal (a metric, a log query or an activity log event) and the condition. For example, CPU above 80% on a VM.
- One or more action groups, which say who to notify and what to run when the rule fires. You can attach up to five action groups to one rule.

Main alert types:

| Type | Based on |
| --- | --- |
| Metric alerts | Metric values checked at regular intervals, with static or dynamic thresholds |
| Log search alerts | A Log Analytics query run on a schedule |
| Activity log alerts | Activity log events. Service Health and Resource Health alerts are of this type. |
| Smart detection alerts | Anomalies that Application Insights detects automatically |
| Prometheus alerts | Prometheus metrics, using PromQL |

Action groups can notify people by email, SMS, voice call or Azure mobile app push notification. They can also trigger automation: an Automation runbook, an Azure Function, a Logic Apps workflow (for example to post in Microsoft Teams), an ITSM incident, an Event Hub or a webhook. One action group can be reused by many alert rules, and the same action groups work for Azure Monitor, Service Health and Azure Advisor. Fired alerts are kept for 30 days.

### Application Insights

Application Insights is the application performance monitoring (APM) feature of Azure Monitor. It watches live web applications, whether they run in Azure, on-premises or in another cloud. It can show:

- Request rates, response times and failure rates.
- Calls to dependencies and how long they take.
- Page views, users, sessions and how users move through the app.
- An application map of components and how they interact.
- Live metrics in real time.
- Availability, through tests that send synthetic requests to your endpoints so you know the app responds even when real traffic is low.

The Learn module says you set it up by adding an SDK to your code or by enabling an agent without code changes. The current product docs recommend OpenTelemetry for most server-side apps, using the Microsoft OpenTelemetry Distro (or the Azure Monitor OpenTelemetry Distro for Java). Some platforms still offer automatic instrumentation without code changes, and browser apps use the Application Insights JavaScript SDK.

## Coming from AWS

Microsoft's AWS comparison maps Amazon CloudWatch and AWS X-Ray together to Azure Monitor. It notes that on AWS you typically use both, while on Azure you add Application Insights, a feature of Azure Monitor, for in-depth application performance monitoring. AWS Trusted Advisor maps to Azure Advisor, and the AWS Health Dashboard maps to Azure Resource Health. AWS CloudTrail maps to the Azure activity log, which records subscription-level events such as a resource being modified or a VM being started.

## Exam tips

- "Recommendations to improve cost, security, reliability, performance or operations" means Azure Advisor. It has exactly five categories.
- "Is Azure having an outage that affects my resources?" means Service Health. "Is Azure down anywhere in the world?" means the Azure status page. "Why is this one VM unavailable?" means Resource Health.
- Service Health is about Azure's own health. Azure Monitor is about your resources and applications.
- Log Analytics is where you write queries (KQL). Alerts fire on conditions. Application Insights monitors application performance. Expect a question that asks you to pick one of the three.
- An alert rule defines the condition and an action group defines the response. Action groups are reusable across rules and across Monitor, Service Health and Advisor.
- Application Insights works for apps hosted outside Azure too.
- Advisor recommends but never enforces. Enforcement is Azure Policy.

## Check yourself

1. Users report that a web app is slow. You want to see response times, failing requests and slow dependency calls. Which tool do you use?
   <details><summary>Answer</summary>Application Insights, the APM feature of Azure Monitor.</details>
2. You want an email and an SMS whenever Microsoft schedules maintenance that affects the regions your subscription uses. What do you configure?
   <details><summary>Answer</summary>A Service Health alert (an activity log alert) with an action group that sends email and SMS.</details>
3. A VM shows as Unavailable in Resource Health after someone stopped it. Is this a platform or a non-platform event?
   <details><summary>Answer</summary>A non-platform event, because a user action caused it. Platform events come from Azure itself, like an unplanned host reboot.</details>
4. Your manager asks for a list of ways to reduce spending on existing resources, without you writing any queries. Where do you look first?
   <details><summary>Answer</summary>Azure Advisor's cost recommendations, also visible in Cost Management.</details>
5. You need to search the last 24 hours of logs from 50 VMs for a specific error message. Which tool do you use, and with which language?
   <details><summary>Answer</summary>Log Analytics, querying the Log Analytics workspace with Kusto Query Language (KQL), or using simple mode.</details>
6. You want a VM's CPU over 80% to post a message in Teams and start a runbook. What two pieces do you set up?
   <details><summary>Answer</summary>A metric alert rule for the CPU condition and an action group containing a Logic Apps action (for Teams) and an Automation runbook action.</details>
7. A colleague says "Azure is down" and you want to check quickly without signing in. Where do you look?
   <details><summary>Answer</summary>The public Azure status page, which shows widespread incidents across all regions. Service Health then shows whether your own services are affected.</details>
8. Which Advisor category would flag a single VM that has no redundancy for a business-critical app?
   <details><summary>Answer</summary>Reliability, which looks for risks to the continuity of business-critical applications.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-monitoring-tools-azure/
- https://learn.microsoft.com/training/modules/describe-monitoring-tools-azure/2-describe-purpose-of-azure-advisor
- https://learn.microsoft.com/training/modules/describe-monitoring-tools-azure/3-describe-azure-service-health
- https://learn.microsoft.com/training/modules/describe-monitoring-tools-azure/4-describe-azure-monitor
- https://learn.microsoft.com/azure/advisor/advisor-overview
- https://learn.microsoft.com/azure/cost-management-billing/costs/overview-cost-management
- https://learn.microsoft.com/azure/service-health/overview
- https://learn.microsoft.com/azure/service-health/azure-status-overview
- https://learn.microsoft.com/azure/service-health/service-health-portal-update
- https://learn.microsoft.com/azure/service-health/resource-health-overview
- https://learn.microsoft.com/azure/azure-monitor/fundamentals/overview
- https://learn.microsoft.com/azure/azure-monitor/logs/log-analytics-overview
- https://learn.microsoft.com/azure/azure-monitor/alerts/alerts-overview
- https://learn.microsoft.com/azure/azure-monitor/alerts/action-groups
- https://learn.microsoft.com/azure/azure-monitor/app/app-insights-overview
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/
