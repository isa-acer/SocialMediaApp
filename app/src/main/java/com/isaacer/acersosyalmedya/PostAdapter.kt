package com.isaacer.acersosyalmedya

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.isaacer.acersosyalmedya.databinding.RecyclerRowBinding
import com.squareup.picasso.Picasso

class PostAdapter(private val postList:ArrayList<Post>):RecyclerView.Adapter<PostAdapter.PostHolder> (){



    class PostHolder(val binding:RecyclerRowBinding):RecyclerView.ViewHolder(binding.root){

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostHolder {
        val binding= RecyclerRowBinding.inflate(LayoutInflater.from(parent.context),parent,false)


        return  PostHolder (binding)
    }

    override fun getItemCount(): Int {
      return postList.size
    }

    override fun onBindViewHolder(holder: PostHolder, position: Int) {
        // burada recyclerrow daki mail yorumu alcaz

        holder.binding.recyclertext2.text=postList[position].email
        holder.binding.recyclercomment.text=postList[position].comment
        Picasso.get().load(postList[position].downloadurl).into(holder.binding.recyclerimag)
        //Firebase’den aldığın resimleri, Picasso sayesinde RecyclerView’de otomatik olarak yüklüyorsun.
        //
    }
}