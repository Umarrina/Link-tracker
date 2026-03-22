<?xml version="1.0" encoding="UTF-8"?>
<databaseChangeLog
    xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
    xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog
        http://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-4.31.xsd">

    <include file="classpath:db/migration/V1__create_chats_table.sql" relativeToChangelogFile="false"/>
    <include file="classpath:db/migration/V2__create_links_table.sql" relativeToChangelogFile="false"/>
    <include file="classpath:db/migration/V3__create_subscriptions_table.sql" relativeToChangelogFile="false"/>
    <include file="classpath:db/migration/V4__create_link_tags_table.sql" relativeToChangelogFile="false"/>
</databaseChangeLog>
