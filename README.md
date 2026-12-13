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

#### 12/08/2026 - 12/09/2026

Using JPA and Lombok annotations comes very easy and are very nice abstractions! They're especially handy.

<br>

The hardest part about implementing from the mockup is deciding on constraints to reasonably apply. For example, with a policy number, the length is massively variable, so deciding on @Size restrictions is important because the user should never be punished for entering their actual policy number.

<br>

Implementation order for entities was Claimant -> User -> Claim -> History -> File. This was best for foreign key constraints. Also, when implementing the type attribute of the Claim entity, I found it was necessary to decide which kind of insurance, so I chose Property & Casualty, and will use that going forward.

<br>

Renamed the File class to Attachment in order to not conflict with built-in Java classes. Also, research revealed that I can get rid of the entire History table and rather use the Hibernate Envers library to automatically create audit tables. This is super handy! I was then able to dump the generated Hibernate SQL into my db.migration, editing it slightly to ensure that proper INDEXes were created and that certain non-generated CHECKs were applied.

<br>

Biggest issue I ran into today was handling the .jar and docker building. I had to add a line to application properties to use the .env I had created locally, since the password validation for the database was causing builds to run into errors. New pipeline looks like compose db -> mvn package (for build) -> create fat jar in target/dependencies -> compose up --build.

#### 12/10/2026 - 12/12/2026

I found writing repositories, services, and controllers pretty simple. Implementing error catching and status handling was pretty simple as well. In fact, creating these for the Claimant and Adjuster entities was so simple, that I got clotheslined by the Dunning-Kruger effect when I began implementing the repository for the Claim, haha.

<br>

For the Claim entity, I began by writing the repository like I had for the other two, but very quickly realized that the functionality I wanted from the front end was going to require a lot more nuance. I really want the user to be able to input a wide swath of optional filters and not be limited to the rigidity of the repository derived methods. Research showed me that I should combine derived methods with both Specifications and @Query annotations.

<br>

Specifications are super abstracted, so understanding them on the surface has taken a long time. It has gotten easier as I write them. Grasping them in their context with the eventual service is a whole other beast, but I'll figure it out. Once I have the specifications settled in, I'll work to add @Query annotations where they do the best work (likely in counting and for reporting numbers and figures).
