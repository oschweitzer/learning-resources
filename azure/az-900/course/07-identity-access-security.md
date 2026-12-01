---
tags:
  - azure
  - az-900
  - d2-architecture-services
status: to-review
source: microsoft-learn
---

# Azure identity, access and security

This lesson covers who can sign in to Azure, how they prove it, what they are allowed to do once inside, and how Azure helps you keep the whole environment secure. Expect the exam to test the difference between authentication and authorisation, to ask which Microsoft Entra feature fits a scenario, and to check that you know the Zero Trust principles and the defence-in-depth layers by name.

## Exam objectives covered

- Describe directory services in Azure, including Microsoft Entra ID and Microsoft Entra Domain Services
- Describe authentication methods in Azure, including single sign-on (SSO), multifactor authentication (MFA), and passwordless
- Describe external identities in Azure
- Describe Microsoft Entra Conditional Access
- Describe Azure role-based access control (RBAC)
- Describe the concept of Zero Trust
- Describe the purpose of the defense-in-depth model
- Describe the purpose of Microsoft Defender for Cloud

## Authentication and authorisation

Two words come up throughout this lesson:

- Authentication (AuthN) proves who you are. It is the passport check at the border.
- Authorisation (AuthZ) decides what you may do once your identity is known. It is the visa that says which activities you are allowed.

Microsoft Entra ID mostly handles authentication and sign-in policies. Azure RBAC handles authorisation on Azure resources.

## Directory services: Microsoft Entra ID and Microsoft Entra Domain Services

### Microsoft Entra ID

Microsoft Entra ID is Microsoft's cloud-based identity and access management service. It lets users sign in to Microsoft cloud services such as Microsoft 365 and Azure, and to cloud applications your organisation builds or buys. Every Microsoft 365, Azure or Dynamics CRM Online subscriber already has an Entra tenant. Each new directory gets an initial domain like `contoso.onmicrosoft.com`, and you can add your own custom domain names.

If you know on-premises Active Directory, the idea is familiar. The difference is that Microsoft runs the service and keeps it available globally, while you manage the identities.

Main capabilities:

| Capability | What it does |
| --- | --- |
| Authentication | Verifies identity, with self-service password reset, MFA, banned password lists and smart lockout |
| Single sign-on | Lets one identity reach many applications |
| Application management | Manages cloud and on-premises apps through Application Proxy, SaaS app integration and the My Apps portal |
| Device management | Registers and manages devices (with Microsoft Intune, for example) and enables device-based Conditional Access |

Connecting on-premises Active Directory to Entra ID adds protection, because Microsoft can then detect suspicious sign-ins (from unexpected locations or unknown devices, for example). The tool that does this is Microsoft Entra Connect. It synchronises user identities between on-premises AD and Entra ID so users get a consistent experience, including SSO, MFA and self-service password reset, whether they use on-premises or cloud resources.

### Microsoft Entra Domain Services

Some older applications can't use modern authentication protocols like OAuth or OpenID Connect. They expect a traditional Windows domain with domain join, Group Policy, LDAP and Kerberos or NTLM authentication. Microsoft Entra Domain Services provides exactly those services as a managed offering, so you don't have to deploy, patch or monitor domain controllers in the cloud yourself.

How it works:

- You choose a unique domain name (the namespace) when you create the managed domain.
- Azure deploys two Windows Server domain controllers into your chosen region. This pair is a replica set. Microsoft manages them, including backups and encryption at rest.
- Synchronisation is one-way, from Entra ID to the managed domain. Objects you create directly in the managed domain aren't written back to Entra ID.
- In a hybrid setup, Entra Connect syncs on-premises AD to Entra ID, and Entra ID then syncs to the managed domain.
- Users sign in to the managed domain with their existing Entra credentials and keep their group memberships.

The managed domain is a standalone domain, not an extension of your on-premises domain, although you can configure forest trusts with on-premises AD DS. You can also add replica sets in other regions for disaster recovery.

| Need | Service |
| --- | --- |
| Cloud sign-in, SSO, MFA for modern apps and Microsoft 365 | Microsoft Entra ID |
| Domain join, Group Policy, LDAP, Kerberos/NTLM for legacy apps in Azure, without running DCs | Microsoft Entra Domain Services |
| Sync on-premises AD users into Entra ID | Microsoft Entra Connect |

## Authentication methods: SSO, MFA and passwordless

Microsoft's Learn module places methods on two axes, security and convenience. A password alone is convenient but weak. MFA is more secure but less convenient. Passwordless methods score high on both.

### Single sign-on

Single sign-on (SSO) lets a user sign in once and then use many trusted applications without signing in again. Fewer passwords means fewer reused or forgotten passwords, fewer lockouts and fewer reset requests. It also simplifies administration: when someone changes role or leaves, you update or remove one identity.

SSO is only as strong as the first sign-in. If that initial authenticator is weak, every connected app inherits the weakness, which is why SSO is usually combined with MFA.

### Multifactor authentication

MFA asks for an additional factor during sign-in, so a stolen password alone isn't enough. Factors fall into three categories:

| Category | Examples |
| --- | --- |
| Something you know | Password, answer to a challenge question |
| Something you have | Mobile phone receiving a code or a notification, hardware token |
| Something you are | Fingerprint, face scan |

Two passwords are still a single category, so they don't count as MFA. Microsoft Entra multifactor authentication is the Microsoft service that provides MFA, with options such as a phone call or a mobile app notification.

### Passwordless

Passwordless authentication removes the password completely. After a one-time registration, the user signs in with something they have (a trusted device) plus something they know or are (a PIN or a biometric).

The Learn module lists three passwordless options:

- Windows Hello for Business, for people with their own designated Windows PC. The biometric and PIN credentials are tied to that device, and it supports SSO to on-premises and cloud resources.
- Microsoft Authenticator app, which turns an iOS or Android phone into a sign-in factor. The user matches a number on screen and confirms with a biometric or PIN.
- FIDO2 security keys, hardware devices (usually USB, also Bluetooth or NFC) based on the open FIDO2 standard and the WebAuthn specification. They can't be phished because no password exists to steal.

The current Microsoft Entra documentation frames this more broadly under passkeys (FIDO2) and phishing-resistant authentication. It distinguishes device-bound passkeys (FIDO2 security keys, passkeys in Microsoft Authenticator) from synced passkeys stored with a provider such as Apple iCloud Keychain or Google Password Manager. Its list of phishing-resistant methods is Windows Hello for Business, Platform Credential for macOS, synced passkeys, FIDO2 security keys, passkeys in Microsoft Authenticator and certificate-based authentication. For the exam, knowing the three Learn options and that passkeys are built on FIDO2 is enough.

## External identities

An external identity is a person, device or service outside your organisation's tenant. Microsoft Entra External ID groups the features for working with them. External users bring their own identity (a work account, a government-issued digital identity, or a social account like Google or Facebook). Their identity provider handles authentication, and you keep control of authorisation to your apps.

| Capability | Who it is for | Where the user lives | Example |
| --- | --- | --- | --- |
| B2B collaboration | Partners, suppliers, contractors | Represented in your directory, usually as a guest user | Inviting a supplier's staff to a Teams team or a SharePoint site |
| B2B direct connect | Users in another Microsoft Entra organisation, with mutual two-way trust | Not added to your directory | Teams shared channels between two companies |
| External ID in an external tenant (customer identity and access management) | Consumers and business customers of your own apps | A separate tenant configured for external users | Sign-up and sign-in for a retail mobile app, with Google or Facebook accounts |

Guests can be invited by administrators or authorised users. To keep guest access under control over time, you can run access reviews: the guests themselves or a decision maker confirm whether each guest still needs access, and you remove access that is no longer needed.

The Learn module calls the customer capability "External ID for customers (formerly Azure AD B2C)". Current documentation treats Azure AD B2C as a separate legacy product: since 1 May 2025 it is no longer sold to new customers, and Microsoft says it will support it until at least May 2030. New customer-facing apps use External ID in an external tenant.

## Microsoft Entra Conditional Access

Conditional Access is the policy engine Microsoft Entra ID uses to allow, block or challenge access based on signals. In its simplest form, a policy is an if-then statement: if a user wants to reach this app under these conditions, then they must complete this action.

It works in three steps:

1. Signals are collected, such as the user or group, IP location, device platform or state, the application being accessed, and real-time risk detected by Microsoft Entra ID Protection.
2. A decision is made from those signals.
3. The decision is enforced: block access, or grant access, possibly with requirements such as MFA, a compliant or hybrid-joined device, an approved client app, or a password change.

Common uses:

- Require MFA for administrators, or for anyone connecting from outside trusted locations.
- Require MFA for Azure management tasks.
- Allow access to a sensitive app only from managed, compliant devices.
- Allow only approved client apps (for example, restrict which email apps can connect).
- Block sign-ins from unexpected countries or regions, or block legacy authentication protocols.

Conditional Access makes MFA smarter: a user at a known location on a known device might not be prompted, while the same user signing in from an unusual place is challenged or blocked.

Two facts from the product documentation are worth knowing. Conditional Access policies apply after the first factor of authentication has completed. Using Conditional Access requires a Microsoft Entra ID P1 licence (or Microsoft 365 Business Premium), and risk-based policies need ID Protection, which is part of Entra ID P2.

## Azure role-based access control (RBAC)

Azure RBAC is the authorisation system for Azure resources. It answers who can access which resources and what they can do there. It follows the principle of least privilege: give people only the access they need for the task. Instead of setting permissions person by person, you assign roles to users or groups.

### The three parts of a role assignment

| Element | Meaning | Example |
| --- | --- | --- |
| Security principal | Who gets access: a user, group, service principal or managed identity | The Marketing group |
| Role definition | A set of permissions (actions such as read, write, delete) | Contributor |
| Scope | Where the access applies | The `pharma-sales` resource group |

Put together, that example lets every Marketing member create and manage any resource in the `pharma-sales` resource group, and nothing outside it.

### Scopes and inheritance

You can assign roles at four scopes, from broadest to narrowest: management group, subscription, resource group and resource. Permissions flow down. A Reader assignment on a subscription lets the person see every resource group and resource in it. An Owner assignment on a management group gives control over every subscription below it.

### Fundamental built-in roles

Azure has over 100 built-in roles, and you can create custom roles when none fit. These five are the fundamental ones:

| Role | What it allows |
| --- | --- |
| Owner | Full management of all resources, including assigning roles to others |
| Contributor | Full management of all resources, but can't assign roles |
| Reader | View resources only, no changes |
| User Access Administrator | Manage user access to Azure resources (assign roles) |
| Role Based Access Control Administrator | Assign roles through Azure RBAC, but not manage access through other means such as Azure Policy |

Other built-in roles target specific services, such as Virtual Machine Contributor.

### How it is enforced

Azure RBAC is enforced on every action that goes through Azure Resource Manager, whether it comes from the portal, Cloud Shell, PowerShell, the Azure CLI or the REST API. The model is additive: if one assignment gives you read access and another gives you write access on the same resource group, you have both. Assignments are also transitive through nested groups.

The Learn module says RBAC doesn't enforce permissions at the application or data level. The current RBAC documentation is more precise: some services expose data actions, so a role can grant access to the data inside a resource (reading blobs in a storage account, for example). It also describes deny assignments, which block access even when a role would allow it. Using Azure RBAC is free and included in every subscription.

## Zero Trust

Zero Trust is a security model that assumes an attacker may already be inside and checks every request as if it came from an uncontrolled network. Microsoft summarises it as "never trust, always verify". The traditional model trusted anything inside the corporate network perimeter, like a castle with a moat where anyone past the drawbridge can walk around freely. Zero Trust instead checks identity, device and risk at every door, regardless of where the request comes from.

Microsoft's three guiding principles:

| Principle | Meaning |
| --- | --- |
| Verify explicitly | Always authenticate and authorise using all available signals, such as identity, device, resource, environmental, behavioural and risk signals |
| Use least privilege access | Limit access with just-in-time and just-enough access (JIT and JEA), risk-based adaptive policies and data protection |
| Assume breach | Limit the impact of an attack by segmenting access, verifying end-to-end encryption and using analytics for visibility and threat detection |

Microsoft's current Zero Trust guidance renames the third principle "assume compromise (previously referred to as assume breach)". The exam objectives and the Learn module still use "assume breach".

In practice, a user on an unmanaged laptop on public Wi-Fi might get low-risk apps, an MFA prompt for sensitive ones, or a block if the risk is too high. Conditional Access is what Microsoft calls its Zero Trust policy engine.

## Defence in depth

Defence in depth protects data by stacking several layers of security. If an attacker gets through one layer, the next one is already in place. This slows the attack down, removes reliance on any single control and gives security teams alerts to act on. An onion is the usual picture: data sits at the centre, wrapped in layers.

| Layer (outer to inner) | Purpose | Azure examples |
| --- | --- | --- |
| Physical security | Protect buildings and hardware in the datacentre | Microsoft's datacentre access controls |
| Identity and access | Control access to infrastructure and change control, log sign-ins and changes | SSO, MFA, auditing |
| Perimeter | Filter large-scale network attacks before they reach resources | DDoS protection, perimeter firewalls |
| Network | Limit communication between resources, deny by default | Segmentation, restricted inbound internet access, secure connections to on-premises |
| Compute | Secure virtual machines | Secure VM access, endpoint protection, patching |
| Application | Build apps free of vulnerabilities | Storing secrets in Azure Key Vault, security as a design requirement |
| Data | Protect the data attackers are after | Access control, encryption at rest and in transit |

Microsoft applies the same layered approach to the Azure platform itself, from physical datacentres up to identity.

## Microsoft Defender for Cloud

Microsoft Defender for Cloud is a security posture management and threat protection service. It monitors cloud, on-premises, hybrid and multicloud resources, gives recommendations to harden them and raises alerts when it detects threats. The current documentation describes it as a cloud-native application protection platform (CNAPP) made of three parts:

- Cloud security posture management (CSPM) checks and improves the security configuration of resources.
- DevSecOps brings security into code pipelines in GitHub, Azure DevOps and GitLab.
- Cloud workload protection (CWPP) defends workloads such as VMs, containers, storage, databases and serverless functions.

### Assess, secure and defend

The Learn module organises Defender for Cloud around three needs:

| Need | What Defender for Cloud does |
| --- | --- |
| Continuously assess | Tracks your security posture and finds vulnerabilities in VMs, container registries and SQL servers. Defender for Servers integrates with Microsoft Defender for Endpoint for vulnerability findings. |
| Secure | Builds on Azure Policy, evaluates resources against the Microsoft cloud security benchmark (MCSB), produces prioritised recommendations and calculates a secure score |
| Defend | Raises security alerts with remediation steps, correlates related alerts into incidents, and offers advanced protections such as just-in-time VM access |

### Coverage

- Azure resources are covered natively, with no extra deployment for many services, because Defender for Cloud is built into Azure.
- On-premises and other non-Azure machines are protected by connecting them with Azure Arc and enabling Defender plans.
- Amazon Web Services and Google Cloud Platform accounts can be connected for posture assessment and workload protection, including Amazon EKS clusters and EC2 instances.

Foundational CSPM, which includes the secure score, security recommendations and multicloud coverage, is free. Paid Defender plans (Defender CSPM, Defender for Servers, Defender for Storage, Defender for Containers, Defender for Databases and others) add deeper protection for specific workloads. Microsoft is also bringing Defender for Cloud into the Microsoft Defender portal, so some features now appear there as well as in the Azure portal.

## Coming from AWS

| AWS | Azure |
| --- | --- |
| AWS IAM and IAM Identity Center | Microsoft Entra ID (identities, SSO, MFA) |
| AWS IAM permissions | Azure RBAC |
| AWS Directory Service | Microsoft Entra Domain Services |
| AD Connector | Microsoft Entra Connect |
| Amazon Cognito | Microsoft identity platform and Microsoft Entra External ID |
| Amazon Inspector | Microsoft Defender for Cloud |
| AWS Shield | Azure DDoS Protection |

Microsoft's comparison maps AWS IAM to both Microsoft Entra ID and Azure RBAC. In Azure, Entra ID holds the identities and Azure RBAC holds the permissions on resources, so expect to work with two services where AWS uses one.

## Exam tips

- If the scenario needs domain join, Group Policy, LDAP or Kerberos for a legacy app without managing domain controllers, the answer is Microsoft Entra Domain Services, not Entra ID.
- MFA means factors from different categories. A password plus a security question is still one category (something you know).
- Conditional Access decides access from signals, while RBAC decides what an already signed-in identity can do on Azure resources. Questions often swap the two.
- Contributor can manage everything but can't grant access to others. Among the five fundamental roles, only Owner, User Access Administrator and Role Based Access Control Administrator can assign roles.
- RBAC permissions are inherited from parent to child scopes, so an assignment at subscription level reaches every resource group and resource below it.
- Learn the Zero Trust principles word for word (verify explicitly, use least privilege access, assume breach). A phrase like "trust but verify" isn't one of them.
- In defence in depth, DDoS protection belongs to the perimeter layer and Key Vault secrets to the application layer, and data is always the innermost layer.
- Secure score, recommendations and the Microsoft cloud security benchmark point to Defender for Cloud. Protecting AWS or GCP resources from Azure also points to Defender for Cloud.

## Check yourself

1. A company is moving an old HR application to Azure VMs. The app authenticates users with Kerberos and needs the servers to be domain-joined. The IT team doesn't want to deploy or patch domain controllers. Which service should they use?
   <details><summary>Answer</summary>Microsoft Entra Domain Services. It provides a managed domain with domain join, Group Policy, LDAP and Kerberos/NTLM, and Microsoft runs the domain controllers.</details>

2. Security wants administrators to be prompted for MFA every time, but regular staff only when they sign in from outside the office network. Which feature implements this?
   <details><summary>Answer</summary>Microsoft Entra Conditional Access. Policies use signals such as role and location to decide whether to grant access, require MFA or block.</details>

3. A contractor needs to manage all VMs in one resource group but must not give anyone else access. Which built-in role and scope fit best?
   <details><summary>Answer</summary>Contributor (or Virtual Machine Contributor) at the resource group scope. Contributor can manage resources but can't assign roles, and the resource group scope keeps access away from the rest of the subscription.</details>

4. A user has Reader on a subscription and Contributor on one resource group inside it. What can they do in that resource group?
   <details><summary>Answer</summary>Manage resources as a Contributor. Azure RBAC is additive, so effective permissions are the sum of all assignments.</details>

5. Your company builds a consumer mobile app and wants customers to sign up with their Google or Facebook accounts, managed separately from employees. What should it use?
   <details><summary>Answer</summary>Microsoft Entra External ID in an external tenant, the customer identity and access management option. Azure AD B2C is no longer sold to new customers.</details>

6. Which defence-in-depth layer does Azure DDoS Protection belong to, and which layer is at the centre of the model?
   <details><summary>Answer</summary>DDoS protection sits in the perimeter layer. Data is the innermost layer that all the others protect.</details>

7. A security team wants one place to see a secure score for its Azure subscriptions, get hardening recommendations and also assess its AWS accounts. Which service fits?
   <details><summary>Answer</summary>Microsoft Defender for Cloud. Its free Foundational CSPM includes the secure score, recommendations and multicloud coverage for AWS and GCP.</details>

8. Which Zero Trust principle is applied when an engineer receives admin rights for two hours only, to fix an incident?
   <details><summary>Answer</summary>Use least privilege access, through just-in-time access.</details>

## Sources

- https://learn.microsoft.com/en-us/credentials/certifications/resources/study-guides/az-900
- https://learn.microsoft.com/training/modules/describe-azure-identity-access-security/
- https://learn.microsoft.com/training/modules/describe-azure-identity-access-security/2-directory-services
- https://learn.microsoft.com/training/modules/describe-azure-identity-access-security/3-authentication-methods
- https://learn.microsoft.com/training/modules/describe-azure-identity-access-security/4-external-identities
- https://learn.microsoft.com/training/modules/describe-azure-identity-access-security/5-conditional-access
- https://learn.microsoft.com/training/modules/describe-azure-identity-access-security/6-role-based-access-control
- https://learn.microsoft.com/training/modules/describe-azure-identity-access-security/7-describe-zero-trust-model
- https://learn.microsoft.com/training/modules/describe-azure-identity-access-security/8-describe-defense-depth
- https://learn.microsoft.com/training/modules/describe-azure-identity-access-security/9-describe-microsoft-defender-for-cloud
- https://learn.microsoft.com/en-us/entra/fundamentals/what-is-entra
- https://learn.microsoft.com/en-us/entra/identity/domain-services/overview
- https://learn.microsoft.com/en-us/entra/identity/authentication/concept-authentication-methods
- https://learn.microsoft.com/en-us/entra/identity/authentication/concept-authentication-passwordless
- https://learn.microsoft.com/en-us/entra/external-id/external-identities-overview
- https://learn.microsoft.com/azure/active-directory-b2c/faq
- https://learn.microsoft.com/en-us/entra/identity/conditional-access/overview
- https://learn.microsoft.com/en-us/azure/role-based-access-control/overview
- https://learn.microsoft.com/azure/role-based-access-control/rbac-and-directory-admin-roles
- https://learn.microsoft.com/azure/role-based-access-control/built-in-roles
- https://learn.microsoft.com/en-us/security/zero-trust/zero-trust-overview
- https://learn.microsoft.com/azure/security/fundamentals/overview
- https://learn.microsoft.com/en-us/azure/defender-for-cloud/defender-for-cloud-introduction
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/security-identity
- https://learn.microsoft.com/en-us/azure/architecture/aws-professional/services
