import React, { useState } from 'react';
import axios from 'axios';

function App() {
    const [arquivos, setArquivos] = useState([]);
    const [filtro, setFiltro] = useState('nitidez');
    const [valorParam, setValorParam] = useState(90);
    const [imagensProcessadas, setImagensProcessadas] = useState([]);
    const [loading, setLoading] = useState(false);
    const [imagemSelecionada, setImagemSelecionada] = useState(null);

    const enviar = async () => {
        if (arquivos.length === 0) return alert("Selecione as imagens!");
        setLoading(true);

        const formData = new FormData();
        Array.from(arquivos).forEach(f => formData.append('arquivos', f));
        formData.append('filtro', filtro);
        formData.append('param', valorParam);

        try {
            const res = await axios.post('http://localhost:8080/api/processar', formData);

            const novos = res.data.map(img => ({
                url: img,
                filtro: filtro,
                valor: valorParam,
                hora: new Date().toLocaleTimeString()
            }));

            setImagensProcessadas(prev => [...novos, ...prev]);
        } catch (e) {
            alert("Erro 500: Verifique o console do IntelliJ e o formato da imagem!");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="min-h-screen bg-gradient-to-br from-slate-950 via-slate-900 to-cyan-950 p-6 md:p-12 font-sans">
            <div className="max-w-7xl mx-auto">

                {/* HEADER */}
                <header className="bg-slate-900/70 backdrop-blur-xl border border-cyan-500/20 shadow-2xl rounded-[35px] p-10 mb-10">
                    <div className="flex items-center justify-between flex-wrap gap-6">
                        <div>
                            <h1 className="text-4xl md:text-5xl font-black text-white">
                                VisionLab AI
                            </h1>
                            <p className="text-cyan-300 font-medium mt-2">
                                Processamento Digital de Imagens
                            </p>
                        </div>

                        <div className="bg-cyan-500/10 border border-cyan-400/20 px-5 py-3 rounded-2xl">
                            <span className="text-cyan-300 text-sm font-bold uppercase tracking-widest">
                                Sistema Online
                            </span>
                        </div>
                    </div>
                </header>

                {/* PAINEL */}
                <div className="bg-slate-900/70 backdrop-blur-xl border border-cyan-500/20 shadow-2xl rounded-[35px] p-8 mb-12 flex flex-col lg:flex-row gap-8 items-end">

                    {/* Upload */}
                    <div className="flex-1 w-full">
                        <label className="block text-xs font-black text-cyan-400 uppercase mb-3 tracking-widest">
                            Upload de Imagens
                        </label>

                        <input
                            type="file"
                            multiple
                            onChange={e => setArquivos(e.target.files)}
                            className="w-full text-sm text-slate-300 
                            file:bg-cyan-500 
                            file:text-slate-950 
                            file:px-6 
                            file:py-3 
                            file:rounded-full 
                            file:border-0 
                            file:font-black 
                            hover:file:bg-cyan-400 
                            cursor-pointer"
                        />
                    </div>

                    {/* Select */}
                    <div className="w-full lg:w-72">
                        <label className="block text-xs font-black text-cyan-400 uppercase mb-3 tracking-widest">
                            Filtros
                        </label>

                        <select
                            value={filtro}
                            onChange={e => setFiltro(e.target.value)}
                            className="w-full bg-slate-800 border border-slate-700 text-white rounded-2xl p-4 font-bold outline-none focus:ring-2 focus:ring-cyan-500"
                        >
                            <option value="nitidez">Nitidez</option>
                            <option value="laplace">Laplaciano</option>
                            <option value="sobel">Sobel</option>
                            <option value="rotacionar">Rotação (Graus)</option>
                            <option value="redimensionar">Redimensionar (%)</option>
                            <option value="ruido_salt_pepper">Ruído Salt & Pepper</option>
                            <option value="filtro_media">Filtro Média</option>
                            <option value="filtro_mediana">Filtro Mediana</option>
                        </select>
                    </div>

                    {/* Valor */}
                    {(filtro === 'rotacionar' || filtro === 'redimensionar') && (
                        <div className="w-full lg:w-40">
                            <label className="block text-xs font-black text-cyan-400 uppercase mb-3 tracking-widest">
                                Valor
                            </label>

                            <input
                                type="number"
                                value={valorParam}
                                onChange={e => setValorParam(e.target.value)}
                                className="w-full bg-slate-800 border border-slate-700 text-white rounded-2xl p-4 font-bold outline-none focus:ring-2 focus:ring-cyan-500"
                            />
                        </div>
                    )}

                    {/* Botão */}
                    <button
                        onClick={enviar}
                        disabled={loading}
                        className={`
                        w-full lg:w-auto
                        px-12 py-4
                        rounded-2xl
                        font-black
                        uppercase
                        tracking-widest
                        shadow-2xl
                        transition-all duration-300
                        ${loading
                                ? 'bg-slate-700 text-slate-400'
                                : 'bg-cyan-500 hover:bg-cyan-400 text-slate-950 hover:scale-105 active:scale-95'
                            }
                        `}
                    >
                        {loading ? 'Processando...' : 'Aplicar Filtro'}
                    </button>
                </div>

                {/* GRID */}
                <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-10">

                    {imagensProcessadas.map((item, i) => (
                        <div
                            key={i}
                            className="group bg-slate-900/70 border border-cyan-500/10 rounded-[30px] overflow-hidden shadow-xl hover:shadow-cyan-500/20 transition-all duration-500"
                        >

                            {/* Imagem */}
                            <div
                                className="aspect-square overflow-hidden bg-slate-950 cursor-zoom-in relative"
                                onClick={() => setImagemSelecionada(item.url)}
                            >
                                <img
                                    src={item.url}
                                    alt="PDI"
                                    className="w-full h-full object-contain group-hover:scale-110 transition-all duration-700"
                                />

                                <div className="absolute top-4 right-4 bg-black/60 backdrop-blur-md px-3 py-1 rounded-full text-cyan-300 text-xs font-bold uppercase">
                                    {item.filtro}
                                </div>
                            </div>

                            {/* Info */}
                            <div className="p-6">

                                <p className="text-white font-bold capitalize">
                                    {item.filtro}
                                </p>

                                <p className="text-slate-400 text-sm mt-1">
                                    {item.hora}
                                </p>

                            </div>
                        </div>
                    ))}

                </div>

                {/* MODAL */}
                {imagemSelecionada && (
                    <div
                        className="fixed inset-0 z-50 bg-black/90 backdrop-blur-lg flex flex-col items-center justify-center p-6"
                        onClick={() => setImagemSelecionada(null)}
                    >
                        <img
                            src={imagemSelecionada}
                            alt="Full"
                            className="max-w-full max-h-[80vh] rounded-3xl shadow-2xl border border-cyan-500/20"
                        />
                    </div>
                )}

            </div>
        </div>
    );
}

export default App;