//////////////////////////////////////////////////////////////////////
/*
Copyright 2025 Lou Rosas

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program. If not, see <http://www.gnu.org/licenses/>.
*/
package rosas.lou.runnables;

import java.lang.*;
import java.util.*;
import java.io.*;
import rosas.lou.runnables.*;
import rosas.lou.clock.*;

public class LaunchSystemZero extends LaunchSystem 
implements Runnable{
   private enum Sim{NO, YES}

   private LaunchStateSubstate.State             INIT  = null;
   private LaunchStateSubstate.State             PREL  = null;
   private LaunchStateSubstate.State             IGNI  = null;
   private LaunchStateSubstate.State             LAUN  = null;
   private LaunchStateSubstate.State             ASCE  = null;
   private LaunchStateSubstate.PreLaunchSubstate SET   = null;
   private LaunchStateSubstate.PreLaunchSubstate CONT  = null;
   private LaunchStateSubstate.PreLaunchSubstate FUEL  = null;
   private LaunchStateSubstate.PreLaunchSubstate HOLD  = null;
   private LaunchStateSubstate.IgnitionSubstate  IGN   = null;
   private LaunchStateSubstate.IgnitionSubstate  BUP   = null;
   private LaunchStateSubstate.AscentSubstate    STG   = null;
   private LaunchStateSubstate.AscentSubstate    IGNE  = null;

   private LaunchStateSubstate stateSubstate;

   private Object              obj;
   private Thread              rt0;   //Probably not needed
   private boolean             start; //related to threading
   private boolean             kill;  //related to threading

   {
      INIT = LaunchStateSubstate.State.INITIALIZE;
      PREL = LaunchStateSubstate.State.PRELAUNCH;
      IGNI = LaunchStateSubstate.State.IGNITION;
      LAUN = LaunchStateSubstate.State.LAUNCH;
      ASCE = LaunchStateSubstate.State.ASCENT;
      SET  = LaunchStateSubstate.PreLaunchSubstate.SET;
      CONT = LaunchStateSubstate.PreLaunchSubstate.CONTINUE;
      FUEL = LaunchStateSubstate.PreLaunchSubstate.FUELING;
      HOLD = LaunchStateSubstate.PreLaunchSubstate.HOLD;
      IGN  = LaunchStateSubstate.IgnitionSubstate.IGNITION;
      BUP  = LaunchStateSubstate.IgnitionSubstate.BUILDUP;
      STG  = LaunchStateSubstate.AscentSubstate.STAGING;
      IGNE = LaunchStateSubstate.AscentSubstate.IGNITEENGINES;

      stateSubstate = null;
      obj           = null;
      rt0           = null;
      start         = false;
      kill          = false;
   };

   ////////////////////////////Constructors///////////////////////////
   //
   //
   //
   public LaunchSystemZero(){
      System.out.println("LaunchSystemZero");
      this.obj = new Object();
      this.setUpThread();
   }

   ///////////////////////////Public Methods//////////////////////////

   //////////////////////LaunchSystem Overrides///////////////////////
   //
   //
   //
   public void addSubscriber(Subscriber subscriber){
      try{
         this.publisher.addSubscriber(subscriber);
      }
      catch(NullPointerException npe){
         this.setPublisher(new LaunchSystemZeroPublisher());
         this.publisher.addSubscriber(subscriber);
      }
   }

   //
   //
   //
   public void initialize(String file){
      System.out.println(file);
      //Set the Launch State Substate to initialize
      this.stateSubstate=new LaunchStateSubstate(INIT,null,null,null);
      this.initializeRocket(file);
      this.initializeLaunchPlatform(file);
   }

   //
   //
   //
   public void initialize(String file, boolean isSim){
      this.initialize(file);
      this.rocket.setSimulation(isSim);
      this.launchPlatform.setSimulation(isSim);
   }

   //////////////////////////Private Methods//////////////////////////
   //
   //
   //
   private void initializeLaunchPlatform(String file){
      //If the Rocket is NULL, go ahead and set the Rocket first...
      //Need the Rocket for the Platform to initialize (essentially)
      if(this.rocket == null){
         this.initializeRocket(file);
      }
      if(this.launchPlatform == null){
         this.setLaunchPlatform(new GenericLaunchPlatform());
      }
      try{
         Rocket r = (Rocket)this.rocket;
         ((LaunchPlatform)this.launchPlatform).addRocket(r);
         this.launchPlatform.initializeComponent(file);
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      catch(IOException ioe){
         this.publisher.publish(ioe);
      }
      try{
         this.launchPlatform.setStateSubstate(this.stateSubstate);
      }
      catch(NullPointerException npe){
         npe.printStackTrace();
      }
      try{
         Object o = this.launchPlatform.initializationStatus();
         LaunchPlatformData launchPlatformData=(LaunchPlatformData)o;
         this.publisher.publish(launchPlatformData);
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      /*
      try{
         Rocket r = (Rocket)this.rocket;
         ((LaunchPlatform)this.launchPlatform).addRocket(r);
         this.launchPlatform.initializeComponent(file);
      }
      catch(NullPointerException npe){
         this.setLaunchPlatform(new GenericLaunchPlatform());
         try{
            Rocket r = (Rocket)this.rocket;
            ((LaunchPlatform)this.launchPlatform).addRocket(r);
            this.launchPlatform.initializeComponent(file);
         }
         catch(IOException ioe){
            this.publisher.publish(ioe);
         }
         catch(ClassCastException cce){
            cce.printStackTrace();
         }
      }
      catch(IOException ioe){
         this.publisher.publish(ioe);
      }
      try{
         this.launchPlatform.setStateSubstate(this.stateSubstate);
      }
      catch(NullPointerException npe){
         npe.printStackTrace();
      }
      try{
         Object o = this.launchPlatform.initializationStatus();
         LaunchPlatformData launchPlatformData=(LaunchPlatformData)o;
         this.publisher.publish(launchPlatformData);
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
      */
   }

   //
   //
   //
   private void initializeRocket(String file){
      if(this.rocket == null){
         this.setRocket(new GenericRocket());
      }
      try{
         this.rocket.initializeComponent(file);
         this.rocket.setStateSubstate(this.stateSubstate);
      }
      catch(IOException ioe){
         this.publisher.publish(ioe);
      }
      catch(NullPointerException npe){
         npe.printStackTrace();
      }
      try{
         RocketData rocketData = null;
         rocketData = (RocketData)this.rocket.initializationStatus();
         this.publisher.publish(rocketData);
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
         System.exit(1);
      }
   }

   //
   //
   //
   private void monitorLaunchPlatform(){
      //TEST PRINTS-->REMOVE
      System.out.println("////////////////////////////////////////");
      System.out.println("Launch System Zero:  Monitor Launch Ptfm");
      System.out.println("////////////////////////////////////////");
   }

   //
   //
   //
   private void monitorPayload(){
      //TEST PRINTS-->REMOVE
      System.out.println("////////////////////////////////////////");
      System.out.println("Launch System Zero:  Monitor Payload");
      System.out.println("////////////////////////////////////////");
   }

   //
   //
   //
   private void monitorRocket(){
      try{
         RocketData rocketData = null;
         rocketData = (RocketData)this.rocket.monitor();
         this.publisher.publish(rocketData);
      }
      catch(ClassCastException cce){
         cce.printStackTrace();
      }
      catch(NullPointerException npe){
         //Test Print...remove!!
         npe.printStackTrace();
      }
   }

   //
   //
   //
   private void setUpThread(){
      this.rt0 = new Thread(this, "LaunchSystemZero");
      this.rt0.start();
   }

   //////////////////Runnable Interface Implementation////////////////
   //
   //
   //
   public void run(){
      try{
         int     count   = 0;
         boolean check   = false;
         int     compare = -1;
         while(true){
            if(this.kill){
               throw new InterruptedException();
            }
            if(this.stateSubstate != null){
               if(this.stateSubstate.state() == INIT){
                  compare = 5000;
               }
               if((compare > 0) && (count++%compare == 0)){
                  check = true;
                  count = 1; //Reset the Counter
               }
            }
            if(check){
               this.monitorRocket();
               this.monitorLaunchPlatform();
               this.monitorPayload();
               check = false;
            }
            Thread.sleep(1);
         }
      }
      catch(InterruptedException ie){}
      catch(NullPointerException npe){
         npe.printStackTrace();
         System.exit(1);
      }
   }
}
//////////////////////////////////////////////////////////////////////
