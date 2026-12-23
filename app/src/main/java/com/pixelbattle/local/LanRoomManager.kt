package com.pixelbattle.local

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Descoberta DNS-SD e transporte TCP em Wi-Fi local.
 * O anfitrião aceita até sete clientes. A integração com o estado da luta,
 * permissões Android e reconexão ainda deve ser feita pela Activity.
 */
class LanRoomManager(context: Context, private val listener: Listener) {
    interface Listener {
        fun onRoomFound(name: String, host: String, port: Int)
        fun onPeerConnected(peer: String, count: Int)
        fun onMessage(peer: String, message: String)
        fun onStatus(message: String)
    }
    private val nsd = context.applicationContext.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val executor = Executors.newCachedThreadPool()
    private val running = AtomicBoolean(false)
    private val clients = CopyOnWriteArrayList<Socket>()
    private var server: ServerSocket? = null
    private var registration: NsdManager.RegistrationListener? = null
    private var discovery: NsdManager.DiscoveryListener? = null
    private val serviceType = "_pixelbattle._tcp."
    private val serviceName = "PixelBattle"

    fun host(port: Int = 0) {
        if (!running.compareAndSet(false,true)) return
        executor.execute {
            try {
                val socketServer=ServerSocket(port); server=socketServer
                val info=NsdServiceInfo().apply { setServiceName(serviceName); setServiceType(serviceType); setPort(socketServer.localPort) }
                val reg=object:NsdManager.RegistrationListener {
                    override fun onRegistrationFailed(i:NsdServiceInfo,e:Int){listener.onStatus("Falha ao publicar sala: $e")}
                    override fun onUnregistrationFailed(i:NsdServiceInfo,e:Int){}
                    override fun onServiceRegistered(i:NsdServiceInfo){listener.onStatus("Sala criada: ${i.serviceName}")}
                    override fun onServiceUnregistered(i:NsdServiceInfo){}
                }
                registration=reg
                nsd.registerService(info,NsdManager.PROTOCOL_DNS_SD,reg)
                listener.onStatus("A aguardar jogadores na rede Wi-Fi local.")
                while(running.get()) {
                    val peer=socketServer.accept()
                    if(clients.size>=7){peer.close();continue}
                    clients+=peer
                    listener.onPeerConnected(peer.inetAddress.hostAddress ?: "Jogador",clients.size)
                    executor.execute { readPeer(peer) }
                }
            } catch(e:Exception) { if(running.get()) listener.onStatus("Erro no anfitrião: ${e.message}"); stop() }
        }
    }

    fun discover() {
        if(discovery!=null) return
        val l=object:NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(type:String){listener.onStatus("A procurar salas nesta rede…")}
            override fun onDiscoveryStopped(type:String){}
            override fun onStartDiscoveryFailed(type:String,code:Int){listener.onStatus("Falha na procura: $code");discovery=null}
            override fun onStopDiscoveryFailed(type:String,code:Int){discovery=null}
            override fun onServiceFound(info:NsdServiceInfo) {
                if(info.serviceType.trimEnd('.')!=serviceType.trimEnd('.')) return
                @Suppress("DEPRECATION")
                nsd.resolveService(info,object:NsdManager.ResolveListener {
                    override fun onResolveFailed(service:NsdServiceInfo,code:Int){}
                    override fun onServiceResolved(service:NsdServiceInfo) {
                        @Suppress("DEPRECATION")
                        val address=service.host?.hostAddress
                        if(address!=null) listener.onRoomFound(service.serviceName,address,service.port)
                    }
                })
            }
            override fun onServiceLost(info:NsdServiceInfo){listener.onStatus("Uma sala deixou de estar disponível.")}
        }
        discovery=l
        nsd.discoverServices(serviceType,NsdManager.PROTOCOL_DNS_SD,l)
    }

    fun join(host:String,port:Int) {
        running.set(true)
        executor.execute {
            try { val socket=Socket(host,port); clients+=socket; listener.onPeerConnected(host,clients.size); readPeer(socket) }
            catch(e:Exception){listener.onStatus("Não foi possível entrar na sala: ${e.message}")}
        }
    }
    fun broadcast(message:String) {
        val safe=message.replace("\n"," ").take(2048)
        executor.execute { clients.toList().forEach { socket ->
            try { PrintWriter(socket.getOutputStream(),true).println(safe) }
            catch(_:Exception){clients.remove(socket);runCatching{socket.close()}}
        } }
    }
    private fun readPeer(socket:Socket) {
        try {
            val reader=BufferedReader(InputStreamReader(socket.getInputStream(),Charsets.UTF_8))
            while(running.get()&&!socket.isClosed){val line=reader.readLine()?:break;listener.onMessage(socket.inetAddress.hostAddress?:"Jogador",line.take(2048))}
        } catch(_:Exception){} finally {clients.remove(socket);runCatching{socket.close()};listener.onStatus("Um jogador desligou-se.")}
    }
    fun stop() {
        running.set(false)
        clients.forEach{runCatching{it.close()}};clients.clear()
        runCatching{server?.close()};server=null
        registration?.let{runCatching{nsd.unregisterService(it)}};registration=null
        discovery?.let{runCatching{nsd.stopServiceDiscovery(it)}};discovery=null
    }
}
