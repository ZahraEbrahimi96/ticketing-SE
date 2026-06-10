create table Users
(
    users_id number primary key,
    Username nvarchar2(15),
    password nvarchar2(64),
    active   number(1)
);
create sequence User_seq start with 1 increment by 1;

create table Person
(
    person_id number primary key,
    name      nvarchar2(15),
    lastName  nvarchar2(20),
    gender    nvarchar2(9),
    age       number,
    email     nvarchar2(60),
    User_Id references Users (users_id)
);
create sequence Person_seq start with 1 increment by 1;

create table Role
(
    roles_id number primary key,
    name     nvarchar2(15)
);
create sequence Role_seq start with 1 increment by 1;

create table Permission
(
    permissions_id number primary key,
    name           nvarchar2(15)
);
create sequence Permission_seq start with 1 increment by 1;

create table Users_Role
(
    User_id number not null,
    Role_id number not null,
    constraint pk_Users_Role primary key (User_id, Role_id),
    constraint fk_Users_Role_Users foreign key (User_id) references Users (users_id) on delete cascade,
    constraint fk_Role_Users_Role foreign key (Role_id) references Role (roles_id) on delete cascade
);

create table Role_Permission
(
    Permission_id number not null,
    Role_id       number not null,
    constraint pk_Permission_Role primary key (Permission_id, Role_id),
    constraint fk_Permission_Role_Permission foreign key (Permission_id) references Permission (permissions_id) on delete cascade,
    constraint fk_Role_Permission_Role foreign key (Role_id) references Role (roles_id) on delete cascade
);

create table Ticket
(
    ticket_id   number primary key,
    title       nvarchar2(20),
    type        nvarchar2(20),
    description nvarchar2(300),
    status      nvarchar2(15),
    priority    nvarchar2(15),
    created_at  timestamp,
    updated_at  timestamp,
    creator references Users (users_id),
    assigned_to references Users (users_id)
);
create sequence Ticket_seq start with 1 increment by 1;

create table Response
(
    response_id  number primary key,
    message      nvarchar2(1000),
    Ticket_id references Ticket,
    responded_at timestamp,
    responder references Users
);
create sequence Response_seq start with 1 increment by 1;