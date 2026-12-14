/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.jujju.webwebwebjava.ioc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.inject.AbstractModule;
import net.jujju.webwebwebjava.services.db.IDbService;
import net.jujju.webwebwebjava.services.db.MySqlDbService;
import net.jujju.webwebwebjava.services.form.IFormParseService;
import net.jujju.webwebwebjava.services.form.MixedFormParseService;
import net.jujju.webwebwebjava.services.hash.IHashService;
import net.jujju.webwebwebjava.services.hash.Md5HashService;
import net.jujju.webwebwebjava.services.kdf.IKdfService;
import net.jujju.webwebwebjava.services.kdf.PbKdf1Service;
import net.jujju.webwebwebjava.services.storage.DiskStorageService;
import net.jujju.webwebwebjava.services.storage.IStorageService;
import net.jujju.webwebwebjava.services.timestamp.ITimestampService;
import net.jujju.webwebwebjava.services.timestamp.TimestampService;

/**
 *
 * @author Адмін
 */
public class IocServicesModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(IHashService.class).to(Md5HashService.class);
        bind(ITimestampService.class).to(TimestampService.class);
        bind(IDbService.class).to(MySqlDbService.class);
        bind(Gson.class).toInstance(
            new GsonBuilder()
                .serializeNulls()
                .setDateFormat("yyyy-MM-d HH:mm:ss")
                .create()
        );
        bind(IKdfService.class).to(PbKdf1Service.class);
        bind(IStorageService.class).to(DiskStorageService.class);
        bind(IFormParseService.class).to(MixedFormParseService.class);
    }
    
}
