# **Harry's Insurance Claims Project**



### **Welcome!**

<br>

I am building this app from the ground up using one of the most popular tech stacks I see listed on job postings.

<br>

This is made entirely by hand. I am not against AI-assisted coding, but with the intention of this project being

to learn, and to prove to potential employers that I am capable, there is relatively no point in me prompting Claude

to build an entire app. I can't add Spring Boot, React, TypeScript, y, and z to my skills section if they aren't skills.

<br>

**So please, browse around and watch my progress!**

<br>

#### 12/07/2026 - Add dbdiagram mockup

<img width="917" height="640" alt="image" src="https://github.com/user-attachments/assets/b1fcaf28-dc05-49eb-95bd-5313c46d2c46" />

<br>

#### 12/08/2026 - []

Using JPA and Lombok annotations comes very easy and are very nice abstractions! They're especially handy.

<br>

The hardest part about implementing from the mockup is deciding on constraints to reasonably apply. For example, with a policy number, the length is massively variable, so deciding on @Size restrictions is important because the user should never be punished for entering their actual policy number.

<br>

Implementation order for entities was Claimant -> User -> Claim -> History -> File. This was best for foreign key constraints. Also, when implementing the type attribute of the Claim entity, I found it was necessary to decide which kind of insurance, so I chose Property & Casualty, and will use that going forward.
