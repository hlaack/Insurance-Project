
    create sequence revinfo_seq start with 1 increment by 50;

    create table adjuster (
        id uuid not null,
        first_name varchar(30) not null,
        last_name varchar(30) not null,
        primary key (id)
    );

    create table adjuster_aud (
        rev integer not null,
        revtype smallint,
        id uuid not null,
        first_name varchar(30),
        last_name varchar(30),
        primary key (rev, id)
    );

    create table claim (
        amount numeric(19,4) not null,
        created_at timestamp(6) with time zone not null,
        updated_at timestamp(6) with time zone not null,
        status varchar(10) not null check ((status in ('SUBMITTED','IN_REVIEW','APPROVED','DENIED','PAID'))),
        adjuster_id uuid,
        claimant_id uuid not null,
        id uuid not null,
        policy_number varchar(16) not null,
        type varchar(30) not null check ((type in ('PERSONAL_AUTO','HOMEOWNERS','RENTERS','COMMERCIAL_PROPERTY','GENERAL_LIABILITY','COMMERCIAL_AUTO','WORKERS_COMPENSATION'))),
        description TEXT,
        primary key (id),
        check (char_length(policy_number) >= 8),
        check (amount >= 0)
    );

    create table claim_aud (
        amount numeric(19,4),
        rev integer not null,
        revtype smallint,
        created_at timestamp(6) with time zone,
        updated_at timestamp(6) with time zone,
        status varchar(10) check ((status in ('SUBMITTED','IN_REVIEW','APPROVED','DENIED','PAID'))),
        adjuster_id uuid,
        claimant_id uuid,
        id uuid not null,
        policy_number varchar(16),
        type varchar(30) check ((type in ('PERSONAL_AUTO','HOMEOWNERS','RENTERS','COMMERCIAL_PROPERTY','GENERAL_LIABILITY','COMMERCIAL_AUTO','WORKERS_COMPENSATION'))),
        primary key (rev, id)
    );

    create table claimant (
        id uuid not null,
        first_name varchar(30) not null,
        last_name varchar(30) not null,
        primary key (id)
    );

    create table claimant_aud (
        rev integer not null,
        revtype smallint,
        id uuid not null,
        first_name varchar(30),
        last_name varchar(30),
        primary key (rev, id)
    );

    create table attachment (
        created_at timestamp(6) with time zone not null,
        size_bytes bigint not null,
        updated_at timestamp(6) with time zone not null,
        status varchar(10) not null check ((status in ('PENDING','UPLOADED','FAILED'))),
        claim_id uuid not null,
        id uuid not null,
        original_file_name varchar(1024) not null,
        storage_key varchar(1024) not null unique,
        mime_type varchar(255) not null,
        primary key (id),
        check (size_bytes >= 0)
    );

    create table revinfo (
        rev integer not null,
        revtstmp bigint,
        primary key (rev)
    );

    alter table if exists adjuster_aud 
       add constraint fk_adjuster_aud
       foreign key (rev) 
       references revinfo;

    alter table if exists claim 
       add constraint fk_claim_adjuster 
       foreign key (adjuster_id) 
       references adjuster;

    alter table if exists claim 
       add constraint fk_claim_claimant 
       foreign key (claimant_id) 
       references claimant;

    alter table if exists claim_aud 
       add constraint fk_claim_aud
       foreign key (rev) 
       references revinfo;

    alter table if exists claimant_aud 
       add constraint fk_claimant_aud
       foreign key (rev) 
       references revinfo;

    alter table if exists attachment
       add constraint fk_attachment_claim 
       foreign key (claim_id) 
       references claim
       on delete cascade;

    create index idx_claim_claimant
        on claim (claimant_id);

    create index idx_claim_adjuster
        on claim (adjuster_id);

    create index idx_attachment_claim
        on attachment (claim_id);